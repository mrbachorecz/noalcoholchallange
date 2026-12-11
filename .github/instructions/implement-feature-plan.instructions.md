---
description: "Use when the user says \"implement <feature-name>\" or asks to implement a named feature plan from a previous AI chat. Find and follow the matching <feature-name>.md file in the workspace."
---

# Implementing named feature plans

- Interpret a request in the form `implement <feature-name>` as a request to implement the plan in the workspace file named `<feature-name>.md`.
- Search the workspace for an exact filename match. Read the entire plan before changing code, then inspect the relevant implementation, tests, and applicable repository instructions.
- Treat the plan as the requested scope: implement its requirements rather than only summarizing or proposing changes. Preserve the plan file unless the user explicitly asks to change it.
- If no exact match exists, or multiple files have that exact name, ask the user which plan they mean instead of guessing.
- Follow the plan and repository conventions, make focused changes, and run the smallest relevant tests or validation commands. Report any plan requirements that could not be completed and why.
