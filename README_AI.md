# Claude Code 설정 현황

> 마지막 업데이트: 2026-01-04

## Dashboard

| 에이전트 | 커맨드 | 스킬 |
|:--------:|:------:|:----:|
| **6** | **8** | **4** |
| `.claude/agents/` | `.claude/commands/` | `.claude/skills/` |

---

## 호출 흐름

```mermaid
flowchart TB
    subgraph User["사용자 입력"]
        CMD["/커맨드 실행"]
    end

    subgraph Commands["커맨드"]
        C1["/ai-readme"]
        C2["/api-docs"]
        C3["/call-agent"]
        C4["/code-review"]
        C5["/command"]
        C6["/commit"]
        C7["/feature-plan"]
        C8["/feature-scaffold"]
    end

    subgraph Targets["실행 대상"]
        subgraph Skills["스킬"]
            S1["cc-feature-implementer"]
            S2["feature-scaffold"]
            S3["update-ai-readme"]
        end
        subgraph Agents["에이전트"]
            A1["code-reviewer"]
        end
        subgraph Direct["직접 실행"]
            D1["api-docs"]
            D2["command"]
            D3["commit"]
        end
    end

    CMD --> Commands
    C1 --> S3
    C2 --> D1
    C3 --> A1
    C4 --> A1
    C5 --> D2
    C6 --> D3
    C7 --> S1
    C8 --> S2
```

---

## 에이전트

> Task 도구로 호출되는 전문화된 서브에이전트

| Name | 설명 | 모델 |
|:-----|:-----|:----:|
| `api-contract-validator` | Controller-ApiSpec 계약 일관성 검증 | inherit |
| `architecture-validator` | 4계층 아키텍처 의존성 규칙 검증 | inherit |
| `code-reviewer` | Spring Boot + Kotlin 시니어 코드 리뷰 (PROACTIVE) | sonnet |
| `context-manager` | Multi-agent 컨텍스트 관리 (PROACTIVE) | opus |
| `n1-query-analyzer` | N+1 쿼리 패턴 정적 분석 | inherit |
| `technical-writer` | 기술 문서 작성 전문가 | - |

---

## 커맨드

> `/명령어`로 직접 호출하는 단축 명령

| 명령어 | 설명 | 호출 대상 |
|:-------|:-----|:----------|
| `/ai-readme` | README_AI.md 관리 (update/read) | update-ai-readme 스킬 |
| `/api-docs` | API HTTP 문서 생성/업데이트 | 직접 실행 |
| `/call-agent` | 서브에이전트 선택 및 호출 | 에이전트 선택 |
| `/code-review` | 코드 리뷰 실행 | code-reviewer 에이전트 |
| `/command` | 사용 가능한 커맨드 목록 표시 | 직접 실행 |
| `/commit` | 커밋 생성 (Conventional Commits) | 직접 실행 |
| `/feature-plan` | 기능 구현 계획 (TDD 기반) | cc-feature-implementer 스킬 |
| `/feature-scaffold` | 4계층 아키텍처 코드 스캐폴딩 | feature-scaffold 스킬 |

---

## 스킬

> 커맨드나 에이전트가 내부적으로 호출하는 상세 로직

| 디렉토리 | 설명 | 포함 파일 |
|:---------|:-----|:----------|
| `cc-feature-implementer/` | 기능 구현 계획 수립 (Phase-based, TDD) | `plan-template.md` |
| `feature-scaffold/` | 4계층 아키텍처 코드 생성 | `SKILL.md` |
| `subagent-creator/` | 커스텀 서브에이전트 생성 | `assets/`, `references/` |
| `update-ai-readme/` | README_AI.md 문서 업데이트 | `templates/` |

---

## 사용 예시

```bash
# 기능 구현 계획 수립
/feature-plan 결제 시스템 구현

# 4계층 코드 스캐폴딩
/feature-scaffold Order

# 코드 리뷰
/code-review

# API 문서 생성
/api-docs Payment

# 커밋 생성
/commit

# 커맨드 목록 확인
/command

# 서브에이전트 호출
/call-agent

# AI 설정 문서 관리
/ai-readme
```

---

## 변경 이력

| 날짜 | 변경 내용 |
|:-----|:----------|
| 2026-01-04 | 초기 README_AI.md 생성 (에이전트 6개, 커맨드 8개, 스킬 4개) |

---

<!-- COMMAND_LIST_START -->
## Quick Reference

```
  /ai-readme            README_AI.md 관리 (update/read)
  /api-docs             API HTTP 문서 생성/업데이트 <DomainName|all>
  /call-agent           서브에이전트 선택 및 호출 [instructions]
  /code-review          코드 리뷰 실행 [file-path|all]
  /command              사용 가능한 커맨드 목록 표시
  /commit               커밋 생성 (Conventional Commits)
  /feature-plan         기능 구현 계획 (TDD 기반)
  /feature-scaffold     4계층 아키텍처 코드 스캐폴딩 <DomainName> [features]
```
<!-- COMMAND_LIST_END -->
