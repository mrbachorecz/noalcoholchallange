---
name: implement-feature-plan
description: Implement a named feature plan. Use when the user says "implement <feature-name>" or asks to implement a plan from an earlier planning chat; the plan is the file <feature-name>.md in the repository.
---

# Implementing named feature plans

Source of truth: `.github/instructions/implement-feature-plan.instructions.md`.

- Treat `implement <feature-name>` as a request to implement the plan in `<feature-name>.md`.
- Find an exact filename match in the workspace (planning sessions put plans in the repository root).
  Read the whole plan before changing code, then read the relevant implementation, tests and any
  applicable repository instructions.
- The plan is the requested scope: implement it, do not just summarize it. Leave the plan file
  unchanged unless the user asks otherwise. It stays untracked.
- If there is no exact match, or several files have that name, ask which one the user means.
- Make focused changes and run the smallest relevant validation: Gradle unit tests for logic
  changes, and the e2e/build helpers in `scripts/` only when the change needs a real device run.
  Report plan requirements that could not be completed and why.
- Stage newly created repository files with explicit paths (`git add -- <paths>`). Do not commit
  unless asked.
