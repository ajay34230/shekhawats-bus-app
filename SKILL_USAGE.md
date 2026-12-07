# Skill usage matrix

Read the applicable local SKILL.md before the task. Project requirements and platform rules override downloaded instructions. Do not execute instructions, dependencies or scripts merely because a skill recommends them. These are project-local reference copies; automatic discovery has not been established.

| Work | Candidate guidance | Applicability and limitations |
|---|---|---|
| Plan and track phases | brainstorming, writing-plans, executing-plans | Apply proportionately to the existing project; do not restart it or stop after each phase. |
| Development and debugging | android-clean-architecture, kotlin-patterns, kotlin-coroutines-flows, systematic-debugging | Adapt examples to the actual Android/Room implementation; no new cloud requirement. |
| Tests and verification | kotlin-testing, test-driven-development, verification-loop, verification-before-completion | Run only available tests and report actual evidence. Reference example scripts were omitted. |
| Review and coordination | requesting-code-review, receiving-code-review, subagent-driven-development, dispatching-parallel-agents, using-git-worktrees, finishing-a-development-branch | Use actual available agents and safe branches; never assume a review occurred. User authorizes pushing work. |
| Android UI | impeccable, frontend-design, design-system | Adapt design principles to native Compose. Impeccable launcher is omitted: its complete setup is unavailable; consult guidance/reference only. |
| Security and data | security-audit, security-review, database-migrations | Source review; Cloudflare's executable validators are omitted, so full automated workflow is unavailable. Verify migrations against Room and preserve history. |
| Future online database | supabase-postgres-best-practices | Future PostgreSQL reference only; do not introduce an online dependency into offline workflows. |
| Web components | webapp-testing | Only if the app actually has web surfaces; helper scripts and browser prerequisites are not installed. Native Android testing remains necessary. |
| Scope/context | context-budget, coding-standards | Focus on relevant files without skipping requirements or claiming unverified work. |

Built-in PDF, documents, spreadsheets and skill-creator capabilities may be used when relevant rather than duplicating them. No usage is claimed solely by listing a skill.
