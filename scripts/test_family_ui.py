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

for choice in ("12 or younger", "13–17", "Prefer not to answer"):
    choose(choice)
    tap_text("Home")
    time.sleep(5)
    assert "MakeItAdsQA" not in logs(), f"{choice}: unexpected app advertising calls"
    print(f"{choice}: home accessible, no app advertising entry points", flush=True)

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
start()
tap_text("12 or younger")
tap_text("Home")
assert "MakeItAdsQA" not in logs()
print("Age reset: fresh process and new age screen", flush=True)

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
