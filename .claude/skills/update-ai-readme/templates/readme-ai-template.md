# Claude Code 설정 현황

> 마지막 업데이트: {{LAST_UPDATED}}

## Dashboard

| 에이전트 | 커맨드 | 스킬 |
|:--------:|:------:|:----:|
| **{{AGENT_COUNT}}** | **{{COMMAND_COUNT}}** | **{{SKILL_COUNT}}** |
| `.claude/agents/` | `.claude/commands/` | `.claude/skills/` |

---

## 호출 흐름

```mermaid
flowchart TB
    subgraph User["사용자 입력"]
        CMD["/커맨드 실행"]
    end

    subgraph Commands["커맨드"]
{{MERMAID_COMMANDS}}
    end

    subgraph Targets["실행 대상"]
        subgraph Skills["스킬"]
{{MERMAID_SKILLS}}
        end
        subgraph Agents["에이전트"]
{{MERMAID_AGENTS}}
        end
        subgraph Direct["직접 실행"]
{{MERMAID_DIRECT}}
        end
    end

    CMD --> Commands
{{MERMAID_LINKS}}
```

<!--
MERMAID_COMMANDS 예시:
        C1["/feature-plan"]
        C2["/code-review"]

MERMAID_SKILLS 예시:
        S1["cc-feature-implementer"]

MERMAID_AGENTS 예시:
        A1["code-reviewer"]

MERMAID_DIRECT 예시:
        D1["api-docs"]

MERMAID_LINKS 예시:
    C1 --> S1
    C2 --> A1
-->

---

## 에이전트

> Task 도구로 호출되는 전문화된 서브에이전트

| Name | 설명 | 모델 |
|:-----|:-----|:----:|
{{AGENT_ROWS}}

<!--
예시 행:
| `code-reviewer` | Spring Boot + Kotlin 시니어 코드 리뷰 | sonnet |
-->

---

## 커맨드

> `/명령어`로 직접 호출하는 단축 명령

| 명령어 | 설명 | 호출 대상 |
|:-------|:-----|:----------|
{{COMMAND_ROWS}}

<!--
예시 행:
| `/feature-plan` | 기능 구현 계획 (TDD 기반) | cc-feature-implementer 스킬 |
-->

---

## 스킬

> 커맨드나 에이전트가 내부적으로 호출하는 상세 로직

| 디렉토리 | 설명 | 포함 파일 |
|:---------|:-----|:----------|
{{SKILL_ROWS}}

<!--
예시 행:
| `cc-feature-implementer/` | 기능 구현 계획 수립 | `plan-template.md` |
-->

---

## 사용 예시

```bash
{{USAGE_EXAMPLES}}
```

<!--
예시:
# 기능 구현 계획 수립
/feature-plan 결제 시스템 구현

# 4계층 코드 스캐폴딩
/feature-scaffold Order

# 코드 리뷰
/code-review
-->

---

## 변경 이력

| 날짜 | 변경 내용 |
|:-----|:----------|
{{CHANGELOG_ROWS}}

---

<!-- COMMAND_LIST_START -->
## Quick Reference

```
{{COMMAND_LIST}}
```
<!-- COMMAND_LIST_END -->