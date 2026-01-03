---
description: Select and call sub-agent
argument-hint: [additional instructions]
---

Show available agent list as a markdown table, then let user select an agent by number.

## Agent List

Output the table below **exactly**:

```
Available Agents:

| No. | Agent | Description |
|-----|-------|-------------|
| 1 | code-reviewer | Spring Boot + Kotlin senior code reviewer (PROACTIVE) |
| 2 | architecture-validator | 4-layer architecture dependency validation |
| 3 | n1-query-analyzer | N+1 query pattern static analysis |
| 4 | api-contract-validator | Controller-ApiSpec contract validation |
| 5 | context-manager | Multi-agent context management (PROACTIVE) |
| 6 | technical-writer | Technical documentation specialist |
| **0** | **refresh** | Re-scan agent list and update this command |

Enter the agent number to call:
```

## User Input Handling

Call the agent corresponding to the user's input number using Task tool.
If invalid number, respond with "Agent not found for that number".

## If refresh selected

1. Scan `.claude/agents/` directory to get all `.md` file list
2. Extract description (description or first descriptive sentence) from each agent file
3. Update the agent list table in this command file (`.claude/commands/call-agent.md`) to current state
4. Report results to user after update

Additional instructions: $ARGUMENTS

---

Always respond in Korean.