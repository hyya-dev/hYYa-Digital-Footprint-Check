#!/usr/bin/env node
// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.
//
// Committee check of a release note in every Play language: back-translates the first line to English and
// says whether the phrase about sensitive apps reads as ADVICE the app gives (reviewed per kind of app) or as the
// app SCANNING / DETECTING installed apps. Writes GooglePlayConsole/notes-meaning-check.json. Reads nothing else.
import { readFileSync, readdirSync, writeFileSync } from "node:fs";
import { batch, report } from "./gemini-client.mjs";
const DIR = new URL("../GooglePlayConsole/localized/", import.meta.url);
const files = readdirSync(DIR).filter((f) => f.endsWith(".json") && !f.startsWith("."));
const schema = { type: "OBJECT", required: ["backTranslation", "reading", "why"], properties: {
  backTranslation: { type: "STRING" }, reading: { type: "STRING", enum: ["ADVICE", "DETECTION", "UNCLEAR"] }, why: { type: "STRING" } } };
const items = files.map((f) => {
  const line = JSON.parse(readFileSync(new URL(f, DIR), "utf8")).releaseNotes.split("\n")[0];
  return { key: f.slice(0, -5), line, schema, temperature: 0, text: `This is one line of an app's release notes, in the language with code ${f.slice(0, -5)}:
${line}

1. Translate it into English as literally as you can (backTranslation).
2. The intended meaning of its part about sensitive apps is: "the advice the app gives was reviewed/checked for each kind of sensitive app".
   It must NOT read as the app scanning, checking or detecting which apps are installed. Say which way a native reader would most
   naturally read it: ADVICE (intended), DETECTION (reads as scanning/detecting apps), or UNCLEAR (could go either way). Give a short reason (why).` };
});
const answers = await batch("gemini-3.7-flash", items, { name: "notes-meaning-check" });
const out = items.map((it) => ({ code: it.key, line: it.line, ...(answers[it.key] instanceof Error ? { error: String(answers[it.key]) } : answers[it.key]) }));
writeFileSync(new URL("../GooglePlayConsole/notes-meaning-check.json", import.meta.url), JSON.stringify(out, null, 2) + "\n");
for (const r of out) if (r.reading !== "ADVICE") console.log(`${r.code}: ${r.reading ?? "ERROR"} — ${r.backTranslation ?? r.error} — ${r.why ?? ""}`);
console.log(`${out.filter((r) => r.reading === "ADVICE").length} of ${out.length} read as advice.`);
report("check-notes-meaning", "committee-check");
