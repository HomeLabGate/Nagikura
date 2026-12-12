#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright (C) 2026 Pourya FA
"""Fail when English and Persian string resources differ."""

from pathlib import Path
import sys
import xml.etree.ElementTree as ET

RESOURCE_TAGS = {"string", "plurals", "string-array"}


def resource_keys(path: Path) -> set[str]:
    keys: set[str] = set()
    for element in ET.parse(path).getroot():
        if element.tag not in RESOURCE_TAGS:
            continue
        name = element.attrib.get("name")
        if not name:
            raise ValueError(f"{path}: {element.tag} without a name")
        key = f"{element.tag}:{name}"
        if key in keys:
            raise ValueError(f"{path}: duplicate resource {key}")
        keys.add(key)
    return keys


def main() -> int:
    root = Path(__file__).resolve().parents[1]
    resources = root / "app" / "src" / "main" / "res"
    english = resource_keys(resources / "values" / "strings.xml")
    persian = resource_keys(resources / "values-fa" / "strings.xml")
    missing_persian = sorted(english - persian)
    missing_english = sorted(persian - english)
    for key in missing_persian:
        print(f"Missing Persian translation: {key}", file=sys.stderr)
    for key in missing_english:
        print(f"Missing English translation: {key}", file=sys.stderr)
    if missing_persian or missing_english:
        return 1
    print(f"Translation check passed: {len(english)} resources in both languages.")
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except (ET.ParseError, ValueError) as error:
        print(f"Translation check failed: {error}", file=sys.stderr)
        sys.exit(1)
