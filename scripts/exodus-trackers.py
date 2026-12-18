#!/usr/bin/env python3
# This Source Code Form is subject to the terms of the Mozilla Public
# License, v. 2.0. If a copy of the MPL was not distributed with this
# file, You can obtain one at https://mozilla.org/MPL/2.0/.
#
# The tracker list this script WRITES is a derivative of the Exodus Privacy tracker database and is licensed under
# the Open Database License (ODbL) 1.0; its entries under the Database Contents License (DbCL) 1.0. See the header it
# writes into Android/app/src/main/assets/exodus-trackers.tsv.
"""
Builds the Android app's offline tracker list from Exodus Privacy's tracker database.

Usage: python3 -I scripts/exodus-trackers.py <trackers.json> [fetched-date]
  <trackers.json> is Exodus's /api/trackers output, e.g. https://reports.exodus-privacy.eu.org/api/trackers, or the
  copy TrackerControl ships at https://raw.githubusercontent.com/TrackerControl/tracker-control-android/master/app/src/main/assets/trackers.json

What it changes (owner, 19 Dec 2026: "why not have them unless some are just noise"):
  - leaves out trackers whose only category is crash reporting, Facebook Flipper (a debugging tool), and entries
    with no code signature (network-only);
  - drops signature parts that match a whole company's code rather than its tracker kit (listed in TOO_BROAD), and
    narrows Pangle to its ad kit;
  - adds parts Exodus lacks (EXTRA): Braze's current package, the core of Meta's SDK;
  - makes every part end at a name boundary ("com.tune" no longer matches "com.tunein");
  - groups Exodus names under one company name where we have sourced what the company says it collects (DISPLAY).
Each part becomes a byte pattern searched in DEX code, e.g. "com.appsflyer." -> "com/appsflyer/".
"""
import json, re, sys

DROP_NAMES = {"Facebook Flipper"}
TOO_BROAD = {"com.tencent.", "org.mozilla.gecko.", "com.bytedance"}
NARROW = {"Pangle": ["com.bytedance.sdk.openadsdk.", "com.pangle.global"]}
EXTRA = {"Braze (formerly Appboy)": ["com.braze."], "Facebook Analytics": ["com.facebook.core."]}
DISPLAY = {
    "Google AdMob": "Google Ads", "Google Firebase Analytics": "Google Analytics", "Google Analytics": "Google Analytics",
    "Facebook Ads": "Meta Ads", "Facebook Audience": "Meta Ads", "Facebook Analytics": "Meta", "Facebook Login": "Meta",
    "Facebook Share": "Meta", "Facebook Places": "Meta", "Facebook Notifications": "Meta",
    "Unity3d Ads": "Unity Ads", "ChartBoost": "Chartboost", "Pangle": "TikTok Ads", "MixPanel": "Mixpanel",
    "Braze (formerly Appboy)": "Braze", "ComScore": "Comscore", "Inmobi": "InMobi",
    "AppLovin (MAX and SparkLabs)": "AppLovin",
}

def pattern(part: str) -> str:
    p = part.replace(".", "/")
    last = part.rstrip(".").split(".")[-1]
    # A package name (lower-case last segment) must end at a boundary; a class name is matched as written.
    if not p.endswith("/") and last[:1].islower():
        p += "/"
    return p

def main():
    src, fetched = sys.argv[1], (sys.argv[2] if len(sys.argv) > 2 else "unknown")
    data = json.load(open(src))
    trackers = data.get("trackers", data)
    trackers = list(trackers.values()) if isinstance(trackers, dict) else trackers
    rows, dropped = [], []
    for t in sorted(trackers, key=lambda x: x["name"].lower()):
        name, cats = t["name"], [c for c in (t.get("categories") or [])]
        sig = (t.get("code_signature") or "").strip()
        if name in DROP_NAMES or cats == ["Crash reporting"] or len(sig) <= 3:
            dropped.append(name); continue
        parts = NARROW.get(name) or [p for p in sig.split("|") if p and p not in TOO_BROAD]
        parts = sorted({pattern(p) for p in parts + EXTRA.get(name, [])})
        if not parts:
            dropped.append(name); continue
        rows.append((DISPLAY.get(name, name), name, ",".join(cats), "|".join(parts)))
    out = [
        "# Tracker list for hYYa Digital Footprint Check (Android), built by scripts/exodus-trackers.py.",
        "# Source: Exodus Privacy tracker database (https://exodus-privacy.eu.org), fetched " + fetched + ".",
        "# Licence: Open Database License (ODbL) 1.0, https://opendatacommons.org/licenses/odbl/1-0/ ;",
        "# contents: Database Contents License (DbCL) 1.0. Changed from the source as the script describes.",
        "# Columns (tab-separated): company shown, Exodus name, Exodus categories, byte patterns ('|'-separated).",
    ] + ["\t".join(r) for r in rows]
    print("\n".join(out))
    print(f"kept {len(rows)}, left out {len(dropped)}: {', '.join(dropped)}", file=sys.stderr)

if __name__ == "__main__":
    main()
