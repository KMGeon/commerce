---
description: Run code review
argument-hint: [file-path or all]
---

Use the code-reviewer agent to perform code review.

## Review Target: $ARGUMENTS

## Review Scope

- No arguments: Review only changed files via `git diff`
- `all`: Review all staged + unstaged changes
- File path: Review only that file

## Checklist

### Critical (Must Fix)
- 4-layer architecture violation
- Missing BaseEntity inheritance
- Security vulnerabilities (SQL Injection, hardcoded passwords)
- Test failures

### Warning (Recommended Fix)
- Convention violations (ApiSpec not implemented, CoreException not used)
- Missing tests
- Performance issues (N+1 queries)

### Suggestion (Consider)
- Code readability improvements
- Refactoring suggestions
- Kotlin idiom usage

## Output Format

```markdown
## Code Review Results

### Critical
1. **[Issue Title]**
   - Location: `file:line`
   - Problem: Description
   - Fix: Suggestion

### Warning
...

### Suggestion
...
```

---

Always respond in Korean.