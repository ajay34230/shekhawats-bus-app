# Installation report

Local reference copies are in `.agents/skills/`; their SKILL.md files and Markdown references
were copied without running upstream scripts, hooks, installers, binaries or model services.
The workspace skill registry has not been modified and automatic discovery is unverified.
Each skill's instructions must be read before application. Copying instructions does not certify
all referenced commands as safe or compatible; executables and non-Markdown dependencies were
intentionally excluded. Review commands and dependencies separately before use. Preserve license
notices and consult `SKILL_REGISTRY.md` for pinned revisions.

Impeccable's launcher can download a binary; it was not executed. Use documented direct-context
fallback after reviewing it. Anthropic webapp-testing scripts were not copied; the built-in browser
is preferred for actual web content, and is not an Android test. Existing document, PDF and
spreadsheet capabilities avoid duplicate installation. The existing Ajay skill was not installed.

Alibaba Open Code Review and Strix require additional runtimes and/or an independently configured
model provider; they have not been installed or run. Do not transmit project data to an external
model service. Supabase guidance is future cloud scope only and is not a Room/SQLite substitute.
Vercel's skills installer and agent-browser were inspected but not executed; no global settings
were changed. Cloudflare audit execution requires its stated isolation controls.

## Other inspected source revisions

| Source | Revision | License | Decision |
|---|---|---|---|
| vercel-labs/agent-skills | 5a37a6329fbad3666c3207392a6a7c0110e92efb | MIT | Web-specific guidance; defer until a relevant web surface exists |
| vercel-labs/agent-browser | f5457eab66a1f086deb6a0052bad0df7003a9b96 | Apache-2.0 | CLI install not run; built-in browser preferred |
| supabase/agent-skills | c9be0e931b7930f7d02126d04774d904c381e7d7 | MIT | Future cloud/Postgres scope; no current dependency |
| alibaba/open-code-review | 22cfc246eec3436e19716c3f2af8a3d7a4bbbf38 | Apache-2.0 | Runtime/provider needed; use manual review until compatible local setup exists |
| usestrix/strix | 8215c77901eb6db6aa31aa719483460b0b9cf8a4 | Apache-2.0 | Runtime, isolation and compatible model needed; not run |
| vercel-labs/skills | 188e8763e0e05713e7afa7d6795fe04271d3d52b | MIT | Installer not executed; no global installation |

The selected Anthropic frontend and web testing sources have individual Apache-2.0 licenses;
PDF, DOCX, XLSX and skill creation have existing equivalents, so duplicates were not installed.
