---
description: Manage README_AI.md (update/read)
---

**First, ask the user using AskUserQuestion tool:**

Question: "Select README_AI.md operation"
Options:
- **update**: Scan .claude/ and update README_AI.md
- **read**: View current configuration summary

---

## Execution by Selection

### If update selected
- Execute update-ai-readme skill
- Scan `.claude/` directory to update README_AI.md
- Use templates/readme-ai-template.md template

### If read selected
- Read README_AI.md file and output **summary** to CLI
- Output format:
  ```
  Claude Code Configuration Status
  ─────────────────────────────────
  Agents: N
  Commands: N
  Skills: N

  [Agents]
  • name - description

  [Commands]
  • /name - description

  [Skills]
  • name - description
  ```

---

Always respond in Korean.