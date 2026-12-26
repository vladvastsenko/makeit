"""Android emulator smoke for the app's explicit advertising requests.
This does not prove that Google Play Services emits no network traffic.
"""
import re
import subprocess
import time
from xml.etree import ElementTree as ET

PKG = "fi.vladi.makeit"

def adb(*args, check=True, timeout=30):
    return subprocess.run(["adb", *args], check=check, capture_output=True,
                          text=True, timeout=timeout).stdout

def tap_text(value, timeout=60):
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        try:
            adb("shell", "uiautomator", "dump", "/sdcard/makeit-qa.xml", timeout=15)
            xml = adb("shell", "cat", "/sdcard/makeit-qa.xml")
            root = ET.fromstring(xml)
            for x in root.iter("node"):
                if x.get("text") == value:
                    a,b,c,d = [int(y) for y in re.findall(r"\d+", x.get("bounds",""))]
                    adb("shell", "input", "tap", str((a+c)//2), str((b+d)//2))
                    return
        except (ET.ParseError, subprocess.SubprocessError, ValueError):
            pass
        time.sleep(1)
    raise AssertionError(f"Cannot find {value!r} in MakeIt UI")

def logs():
    return adb("logcat", "-d", "-s", "MakeItAdsQA:I", "*:S")

def start():
    adb("shell","am","start","-W","-n",f"{PKG}/.MainActivity")

def choose(option):
    adb("shell","am","force-stop",PKG)
    assert "Success" in adb("shell","pm","clear",PKG)
    adb("logcat","-c")
    start()
    tap_text("Start")
    tap_text(option)

def assert_family_mode(choice):
    deadline = time.monotonic() + 40
    while time.monotonic() < deadline:
        observed = logs()
        if "family-config-child" in observed and "family-consent-start" in observed:
            break
        time.sleep(1)
    else:
        raise AssertionError(f"{choice}: missing family advertising configuration")
    deadline = time.monotonic() + 30
    while time.monotonic() < deadline:
        observed = logs()
        if ("family-banner-request" in observed or "family-consent-not-ready" in observed
                or "family-consent-error" in observed):
            break
        time.sleep(1)
    observed = logs()
    if "family-consent-ready" in observed:
        assert "family-banner-request" in observed, f"{choice}: consent ready but banner not requested"
    assert "adult-consent-start" not in observed and "adult-config" not in observed, f"{choice}: adult configuration detected"
    assert "interstitial-request" not in observed, f"{choice}: interstitial request detected"
    # Network/ad inventory may not return a banner. Only report an observed request, not an impression.
    print(f"{choice}: child age treatment configured, adult and interstitial paths absent; banner requested={('family-banner-request' in observed)}", flush=True)

def assert_developer_footer(clickable):
    """The actual settings row is present; only explicit adults get a click action."""
    tap_text("Settings")
    screen = re.findall(r"(\d+)x(\d+)", adb("shell", "wm", "size"))
    width, height = map(int, screen[-1])
    footer = "VLADI Mobile Tools & Vision · vladi.fi"
    try:
        for _ in range(7):
            adb("shell", "uiautomator", "dump", "/sdcard/makeit-qa.xml", timeout=15)
            root = ET.fromstring(adb("shell", "cat", "/sdcard/makeit-qa.xml"))
            parents = {child: parent for parent in root.iter() for child in parent}
            matches = [node for node in root.iter("node") if node.get("text") == footer]
            if matches:
                node = matches[0]
                action = False
                while node is not None:
                    action = action or node.get("clickable") == "true"
                    node = parents.get(node)
                assert action == clickable, f"Developer footer clickable={action}; expected {clickable}"
                print(f"Settings developer footer: visible; clickable={action}", flush=True)
                return
            x = str(int(width * 0.1))
            adb("shell", "input", "swipe", x, str(int(height * 0.75)), x, str(int(height * 0.25)), "400")
        raise AssertionError("Developer footer not visible in Settings")
    finally:
        # Return Settings to its top for the rest of the smoke test.
        x = str(int(width * 0.1))
        for _ in range(3):
            adb("shell", "input", "swipe", x, str(int(height * 0.25)), x, str(int(height * 0.75)), "400")


for choice in ("12 or younger", "13–17", "Prefer not to answer"):
    choose(choice)
    tap_text("Home")
    assert_family_mode(choice)
    assert_developer_footer(clickable=False)

# Changing the age group closes the old SDK process, then a fresh launch re-prompts.
tap_text("Settings")
tap_text("Age range")
tap_text("OK")
for _ in range(10):
    if not adb("shell","pidof",PKG, check=False).strip():
        break
    time.sleep(1)
else:
    raise AssertionError("Age reset did not close the old app process")
adb("logcat","-c")
start()
tap_text("12 or younger")
tap_text("Home")
assert_family_mode("after age reset")
print("Age reset: fresh process and new age screen", flush=True)


def ui_bounds(predicate):
    adb("shell", "uiautomator", "dump", "/sdcard/makeit-qa.xml", timeout=20)
    root = ET.fromstring(adb("shell", "cat", "/sdcard/makeit-qa.xml"))
    for node in root.iter("node"):
        if predicate(node):
            bounds = [int(x) for x in re.findall(r"\d+", node.get("bounds", ""))]
            if len(bounds) == 4 and bounds[2] > bounds[0] and bounds[3] > bounds[1]:
                return bounds
    return None

def wait_bounds(predicate, timeout=60):
    deadline = time.monotonic() + timeout
    while time.monotonic() < deadline:
        try:
            bounds = ui_bounds(predicate)
            if bounds:
                return bounds
        except (ET.ParseError, subprocess.SubprocessError):
            pass
        time.sleep(1)
    raise AssertionError("Expected preview or catalog item did not appear")

# Real editor regression: start a cutting template from the built-in catalog.
# The gesture begins inside the image, not on surrounding blank space.
tap_text("Ideas")
bounds = wait_bounds(lambda n: "With animals 1" in n.get("content-desc", ""))
a,b,c,d = bounds
adb("shell","input","tap",str((a+c)//2),str((b+d)//2))
tap_text("Cutting template")
# The selected catalog image enables several contour controls before the preview.
# Scroll those into view; Compose can expose the image as a generic View.
preview = lambda n: n.get("content-desc") == "Choose image" and n.get("clickable") != "true"
screen = re.findall(r"(\d+)x(\d+)", adb("shell","wm","size"))
screen_w,screen_h = map(int,screen[-1])
bounds = None
for _ in range(10):
    candidate = ui_bounds(preview)
    if candidate is not None and candidate[3] - candidate[1] > 160:
        bounds = candidate
        break
    x = str(int(screen_w*0.15))
    adb("shell","input","swipe",x,str(int(screen_h*0.76)),x,str(int(screen_h*0.40)),"500")
    time.sleep(0.7)
if bounds is None:
    print(adb("shell","cat","/sdcard/makeit-qa.xml")[:12000],flush=True)
    raise AssertionError("Template preview not visible after scrolling the contour controls")
a,b,c,d = bounds
x = (a+c)//2
swipe_start = b + int((d-b)*0.82)
swipe_end = b + int((d-b)*0.18)
adb("shell","input","swipe",str(x),str(swipe_start),str(x),str(swipe_end),"500")
time.sleep(1)
after = ui_bounds(preview)
assert after is None or after[1] < b-12 or after[3] < d-12, f"Preview swallowed one-finger scroll: {(a,b,c,d)} -> {after}"
print("Cutting template: swipe inside preview scrolls the page", flush=True)

choose("18 or older")
deadline = time.monotonic() + 40
while time.monotonic() < deadline:
    if "adult-consent-start" in logs():
        print("Adult: consent entry point enabled", flush=True)
        break
    time.sleep(1)
else:
    raise AssertionError("Adult consent entry point never called")

adb("shell","am","force-stop",PKG)
