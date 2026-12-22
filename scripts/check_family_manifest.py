"""Fail CI if required family privacy protections are lost in manifest merging."""
from pathlib import Path
from xml.etree import ElementTree as ET
ns = "{http://schemas.android.com/apk/res/android}"
blocked = {"com.google.android.gms.permission.AD_ID", "android.permission.READ_PHONE_STATE", "android.permission.READ_BASIC_PHONE_STATE", "android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}
for variant in ("debug", "release"):
    manifests = sorted(Path("app/build/intermediates/merged_manifests", variant).rglob("AndroidManifest.xml"))
    assert manifests, f"Missing merged {variant} manifest"
    for manifest in manifests:
        r = ET.parse(manifest).getroot()
        permissions = {x.get(ns+"name") for x in r if x.tag.startswith("uses-permission")}
        assert not permissions & blocked, (manifest, permissions & blocked)
        assert r.find("application").get(ns+"allowBackup") == "false"
        data = {x.get(ns+"name"): x.get(ns+"value") for x in r.findall("application/meta-data")}
        assert data.get("com.google.android.gms.ads.DELAY_APP_MEASUREMENT_INIT") == "true"
        assert data.get("com.google.android.gms.ads.APPLICATION_ID", "").startswith("ca-app-pub-")
        print(f"{variant}: merged permissions and delayed ad measurement verified: {manifest}")
