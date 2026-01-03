---
name: update-ai-readme
description: Update AI configuration document (README_AI.md). Use when .claude/ or prompt/ changes (project)
---

# Update AI README

Updates README_AI.md to match the current state of .claude/ and prompt/ directories.

## Update Criteria

### Update Required (O)
- New file added (agent, command, skill)
- File deleted
- Filename changed
- Logic/settings/structure changed
- Description changed

### Update Not Required (X)
- Formatting changes (indentation, line breaks)
- Typo fixes
- Whitespace added/removed
- Comments only changed

## Execution Steps

### Step 1: Assess Current State
1. Read current README_AI.md
2. Check [readme-ai-template.md](templates/readme-ai-template.md) template structure

### Step 2: Directory Scan
- `.claude/agents/*.md` - Agent list
- `.claude/commands/*.md` - Command list
- `.claude/skills/*/SKILL.md` - Skill list
- `prompt/*.md` - Prompt files (if applicable)

### Step 3: Analyze Each File
| Item | Extracted Info |
|------|----------------|
| Agent | filename, name, description, model |
| Command | filename, description, call target |
| Skill | directory name, name, template file list |

### Step 4: Compare Changes
- Current README_AI.md vs actual file state
- Determine if changes are meaningful

### Step 5: Update README_AI.md
- Modify only if changes are needed
- Maintain template structure
- Add today's date to changelog

## Template Variables

Replace template file placeholders with actual data:

### Meta Information
| Variable | Description | Example |
|----------|-------------|---------|
| `{{LAST_UPDATED}}` | Last update date | `2026-01-01` |

### Count Information
| Variable | Description |
|----------|-------------|
| `{{AGENT_COUNT}}` | Number of agents |
| `{{COMMAND_COUNT}}` | Number of commands |
| `{{SKILL_COUNT}}` | Number of skills |

### Table Rows (markdown table row format)
| Variable | Description |
|----------|-------------|
| `{{AGENT_ROWS}}` | Agent table rows |
| `{{COMMAND_ROWS}}` | Command table rows |
| `{{SKILL_ROWS}}` | Skill table rows |
| `{{CHANGELOG_ROWS}}` | Changelog rows |

### Mermaid Flowchart (flowchart TB)
| Variable | Description | Example |
|----------|-------------|---------|
| `{{MERMAID_COMMANDS}}` | Command nodes | `C1["/feature-plan"]` |
| `{{MERMAID_SKILLS}}` | Skill nodes | `S1["cc-feature-implementer"]` |
| `{{MERMAID_AGENTS}}` | Agent nodes | `A1["code-reviewer"]` |
| `{{MERMAID_DIRECT}}` | Direct execution nodes | `D1["api-docs"]` |
| `{{MERMAID_LINKS}}` | Command→target links | `C1 --> S1` |

### Content Blocks (markdown format)
| Variable | Description |
|----------|-------------|
| `{{USAGE_EXAMPLES}}` | Command usage examples |

### Quick Reference (CLI cache)
| Variable | Description |
|----------|-------------|
| `{{COMMAND_LIST}}` | Sorted command list for `/command` output |

**Format**: Fixed-width alignment, alphabetical order
```
  /command-name       description [argument-hint]
```

## Output

- **No changes**: "README_AI.md is up to date."
- **Changes made**: Output change summary then update file

## Supporting Files Reference
- [readme-ai-template.md](templates/readme-ai-template.md) - README_AI.md document template

---

Always respond in Korean.