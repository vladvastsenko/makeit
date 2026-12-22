"""Check that every MakeIt language has an entry of the same shape in each UI label bundle."""
import pathlib
import re
from collections import defaultdict

root = pathlib.Path(__file__).resolve().parents[1]
langs = set("en fi et ru sv de fr pl es it lv lt nb da nl pt cs sk hu ro bg hr sl el uk".split())
string = r'"(?:\\.|[^"\\])*"'
entry = re.compile(r'"([a-z]{2})"\s+to\s+(listOf\((?:' + string + r'\s*,?\s*)+\)|' + string + r"(?:\.split\('\|'\))?)")
def arity(value):
    parts = re.findall(string, value)
    if value.startswith("listOf("):
        return len(parts)
    return parts[0].count("|") + 1

total = 0
for path in sorted((root / "app/src/main/java/fi/vladi/makeit").glob("*.kt")):
    groups = defaultdict(list)
    for lang, value in entry.findall(path.read_text(encoding="utf-8")):
        groups[lang].append(arity(value))
    if "en" not in groups:
        continue
    assert set(groups) == langs, f"{path.name}: languages {set(groups) ^ langs}"
    for lang in langs:
        assert groups[lang] == groups["en"], f"{path.name}: mismatched UI bundle lengths in {lang}"
    total += len(groups["en"])
assert total >= 30, f"Unexpected missing UI bundles: {total}"
print(f"Verified {total} label bundles across {len(langs)} languages.")
