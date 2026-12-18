#!/usr/bin/env node
// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
//
// Committee check of a release note in every Play language: back-translates the first line to English and
// says whether it reads as intended (Committee rule for the current note, below) or as a claim the app doesn't make. Writes GooglePlayConsole/notes-meaning-check.json. Reads nothing else.
import { readFileSync, readdirSync, writeFileSync } from "node:fs";
import { batch, report } from "./gemini-client.mjs";
const DIR = new URL("../GooglePlayConsole/localized/", import.meta.url);
const files = readdirSync(DIR).filter((f) => f.endsWith(".json") && !f.startsWith("."));
// en-US is kept as a control: it must come back ADVICE.
const schema = { type: "OBJECT", required: ["backTranslation", "reading", "why"], properties: {
  backTranslation: { type: "STRING" }, reading: { type: "STRING", enum: ["ADVICE", "DETECTION", "UNCLEAR"] }, why: { type: "STRING" } } };
const items = files.map((f) => {
  const line = JSON.parse(readFileSync(new URL(f, DIR), "utf8")).releaseNotes.split("\n")[0];
  return { key: f.slice(0, -5), line, schema, temperature: 0, text: `This is one line of an app's release notes, in the language with code ${f.slice(0, -5)}:
${line}

1. Translate it into English as literally as you can (backTranslation).
2. Committee rule (19 Dec). The approved English is: "Look inside the sensitive apps found on your device: see which ad and
   analytics companies' code is built in, and what that code is said to collect. The Tracker screen now explains what apps can
   send and where to check." Saying that the check finds certain sensitive apps on the device is fine (the English says it).
   It must NOT read as any of: (a) the app scans ALL your apps; (b) it detects or scans for spyware, malware or viruses, or calls
   the apps dangerous, malicious, infected or vulnerable; (c) it shows what apps actually sent. Also flag a wrong meaning of
   "sensitive" (e.g. "vulnerable") or a translated/changed screen name "Tracker". Say ADVICE if it keeps the approved meaning,
   DETECTION if it reads as (a), (b) or (c) or has a wrong meaning, UNCLEAR if a native reader could go either way. Give a short reason (why).` };
});
const answers = await batch("gemini-3.7-flash", items, { name: "notes-meaning-check" });
const out = items.map((it) => ({ code: it.key, line: it.line, ...(answers[it.key] instanceof Error ? { error: String(answers[it.key]) } : answers[it.key]) }));
writeFileSync(new URL("../GooglePlayConsole/notes-meaning-check.json", import.meta.url), JSON.stringify(out, null, 2) + "\n");
for (const r of out) if (r.reading !== "ADVICE") console.log(`${r.code}: ${r.reading ?? "ERROR"} — ${r.backTranslation ?? r.error} — ${r.why ?? ""}`);
console.log(`${out.filter((r) => r.reading === "ADVICE").length} of ${out.length} read as advice.`);
report("check-notes-meaning", "committee-check");
