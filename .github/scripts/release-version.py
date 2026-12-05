"""Set and print the selected release version without reformatting plugin.xml."""

import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

descriptor = Path("resources/META-INF/plugin.xml")
source = descriptor.read_bytes()
current = ET.fromstring(source).findtext("version") or ""
if not re.fullmatch(r"(?:0|[1-9][0-9]*)(?:\.(?:0|[1-9][0-9]*)){2}", current):
    sys.exit("plugin.xml must contain a MAJOR.MINOR.PATCH version.")

major, minor, patch = map(int, current.split("."))
versions = {
    "current": current,
    "patch": f"{major}.{minor}.{patch + 1}",
    "minor": f"{major}.{minor + 1}.0",
    "major": f"{major + 1}.0.0",
}
choice = sys.argv[1]
if choice not in versions:
    sys.exit(f"Unknown release type: {choice}")
version = versions[choice]
if version != current:
    old_element = f"<version>{current}</version>".encode()
    if source.count(old_element) != 1:
        sys.exit("Expected one matching version element in plugin.xml.")
    descriptor.write_bytes(source.replace(old_element, f"<version>{version}</version>".encode()))
print(version)
