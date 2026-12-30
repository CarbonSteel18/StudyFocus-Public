#!/usr/bin/env python3
"""Validate the compatibility lab's manufacturer profile matrix."""

from __future__ import annotations
import argparse
import json
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
CONFIG = ROOT / "config" / "manufacturer-profiles.json"
REPORT_DIR = ROOT / "lab-reports"
EXPECTED_IDS = {"samsung", "google", "xiaomi", "redmi", "oneplus", "realme", "nothing_cmf", "vivo"}


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--manufacturer", help="Validate one matrix profile")
    args = parser.parse_args()

    try:
        data = json.loads(CONFIG.read_text(encoding="utf-8"))
        profiles = data.get("profiles", [])
        ids = [profile.get("id") for profile in profiles]
        errors = []
        if len(ids) != len(set(ids)):
            errors.append("profile IDs must be unique")
        if set(ids) != EXPECTED_IDS:
            errors.append("manufacturer profile set does not match the eight-profile scope")
        policy = data.get("layoutPolicy", {})
        if policy.get("primarySignal") != "allocated_widget_dimensions":
            errors.append("allocated widget dimensions must be the primary layout signal")
        if policy.get("manufacturerIsHintOnly") is not True:
            errors.append("manufacturer must remain a hint, not a hardcoded layout decision")
        if policy.get("mustPreserveActiveSessionOnResize") is not True:
            errors.append("active-session preservation on resize must remain required")
        for profile in profiles:
            aliases = profile.get("manufacturerAliases")
            if not isinstance(aliases, list) or not aliases or not all(
                isinstance(alias, str) and alias.strip() for alias in aliases
            ):
                errors.append(f"{profile.get('id', 'unknown')}: invalid manufacturer aliases")
        if args.manufacturer and args.manufacturer not in ids:
            errors.append(f"selected profile not found: {args.manufacturer}")
    except (OSError, json.JSONDecodeError) as exc:
        print(f"Configuration error: {exc}", file=sys.stderr)
        return 1

    REPORT_DIR.mkdir(parents=True, exist_ok=True)
    report = {
        "profile": args.manufacturer or "all",
        "status": "passed" if not errors else "failed",
        "checks": ["manufacturer scope", "unique IDs", "aliases", "dimension-first layout", "session preservation"],
        "errors": errors,
        "note": "Hosted configuration check only; not a physical-device test."
    }
    output = REPORT_DIR / f"{args.manufacturer or 'all'}.json"
    output.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(report, indent=2))
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
