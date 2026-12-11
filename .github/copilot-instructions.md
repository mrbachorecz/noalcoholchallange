# Repository instructions

## Brainstorming sessions

- If the user frames a session as brainstorming (for example "This is only brainstorming", "This is a brainstorming session", "Let's brainstorm", or otherwise asks for a brainstorming chat), treat the whole session as read-only discussion.
- In a brainstorming session, do not create, modify, delete, rename, or format any project files, and do not create new files in the repository.
- Do not run state-changing git commands (`git add`, `git commit`, `git stash`, `git checkout`, `git reset`, branch changes, etc.); the "Stage newly created files" rule below does not apply.
- Reading files, searching the code, and running read-only commands to inform the discussion is allowed. Present ideas, code sketches, and plans inline in the chat instead of writing them to disk.
- This mode stays in effect until the user explicitly asks to implement or apply changes.

## Debugging sessions

- If the user frames a session as debugging (for example "This is a debugging session", "Let's debug this", or otherwise asks to diagnose an issue), investigate the described topic and identify the likely cause without changing project files.
- During a debugging session, do not create, modify, delete, rename, or format project files, and do not run state-changing git commands.
- Read and search files, and run diagnostic or test commands only when they do not modify project files.
- Present the findings and a concrete proposed fix plan inline in the chat, including affected files, implementation steps, validation, and relevant risks or unknowns. Do not write the plan to a project file.
- Ask whether the user wants the proposed fixes implemented. Wait for explicit approval before changing project files; if approved, proceed with implementation and validation.
- This mode stays in effect until the user explicitly approves implementation or fixes.

## Planning sessions

- If the user frames a session as planning a feature (for example "This is a planning session of the-name-of-the-feature", "Let's plan the-name-of-the-feature", or similar), treat the session as read-only for the project, with one exception: the plan file.
- Do not create, modify, delete, rename, or format any project files other than the plan file, and do not run state-changing git commands; the "Stage newly created files" rule below does not apply.
- This also applies when a session switches to planning midway (for example a brainstorming session that becomes "a planning session of X from now"): start the plan file immediately and include the relevant conclusions from the earlier discussion.
- Read and search the code as needed, then write a plan for the described feature to `<the-name-of-the-feature>.md` directly in the repository root (no subfolder), using the feature name exactly as the user wrote it (kebab-cased, spelling preserved) as the file name.
- This location rule takes precedence over any generic agent or tool default, such as "do not create markdown files for planning" or "put session artifacts in the session workspace/state folder". Never write the plan, or a copy of it, to a session folder, temp folder, scratchpad, `files/` directory, or anywhere outside the repository root. Session-only todo tracking may supplement the plan file but must not replace it.
- Before replying, verify that `<repository root>/<the-name-of-the-feature>.md` exists and shows as `??` in `git status --short`. If the plan was written elsewhere by mistake, move it to the repository root and delete the misplaced copy.
- Every planning answer goes to both places: reply in the chat as usual, and in the same turn update the plan file so it reflects the current state of the plan (merge decisions and revisions into the relevant sections rather than appending a chat log). Mention the plan file path in the reply as a link to the repository-root file (for example `[medal-rework.md](medal-rework.md)`), never a session-folder path.
- The plan file must stay untracked but visible: just create it and leave it unstaged so it shows as `??` in `git status`. Do not `git add` it, and do not add it to `.gitignore` or `.git/info/exclude`.
- If the user asks for supporting planning artifacts (for example HTML mockups or diagrams), put them next to the plan file in the repository root as `<the-name-of-the-feature>-<artifact>.<ext>`. Treat them like the plan file (untracked, unstaged), make them self-contained (no build step, no external dependencies) and link them from the plan file.
- A useful plan covers the goal, affected modules and files, the proposed approach, step-by-step tasks, tests to add or run, and open questions or risks.
- For a user-facing feature, explicitly consider both the phone and the Wear OS module, and record in the plan whether each is affected.
- This mode stays in effect until the user explicitly asks to implement or apply changes.

## Finding the right context

- Read the owning module and its direct dependencies rather than the whole repository. Prefer symbol lookup and scoped searches; list matching filenames before reading bounded sections, and expand scope when callers or contracts require it.
- Run the smallest relevant validation: Gradle unit tests for logic changes. Use the device/emulator helpers in `scripts/` only when the change genuinely needs a real run; always shut the emulators down afterwards.
- Preserve full failure diagnostics, but avoid dumping successful build logs or generated assets into context.

## Stage newly created files

- Before finishing a task, stage every new repository file created as part of that task with `git add -- <explicit file paths>`.
- Check `git status --short` and verify that those files are staged before reporting completion.
- Stage only task-created files. Do not stage unrelated untracked files or changes to existing files unless the user requests it.
- Do not use `git add .` or `git add -A`, force-add ignored files, or stage secrets, temporary files, or session artifacts.
- Preserve existing staged changes and do not create a commit unless the user requests one.
- If staging fails, report the failure explicitly rather than claiming the task is complete.
