---
name: acceptance-review
description: Systematic verification of implementation against design acceptance criteria with structured reporting
source: auto-skill
extracted_at: '2026-06-01T07:54:20.282Z'
---

# Acceptance Review Against Design Specifications

## When to Use

Perform this review when:
- A project phase is complete and needs formal acceptance
- Implementation needs verification against design documents
- Stakeholders need a clear pass/fail report with evidence

## Procedure

### 1. Gather Requirements
- Read the design document to extract all acceptance criteria (AC-XX format)
- Note the exact wording and expected behavior for each criterion

### 2. Examine Implementation
- Read all source code in `src/main/java` (production code)
- Read all test code in `src/test/java` (test coverage)
- Map each AC to relevant implementation files and test methods

### 3. Run Validation
- Execute test suite: `mvn test` (or project-specific test command)
- Record: total tests, failures, errors, skipped
- Note any compilation or runtime issues

### 4. Evaluate Each AC
For each acceptance criterion:
- **Test Coverage**: Is there a test that directly validates this behavior?
- **Code Review**: Does the implementation match the specification?
- **Evidence**: Document the test method name or code location that proves compliance

Judgment rules:
- **PASS**: Test exists and passes, OR code review confirms correct implementation
- **FAIL**: No test coverage AND code review reveals issue, OR test fails

### 5. Generate Report

Use two-section format:

**Section 1: Summary** (for quick decision-making)
```markdown
## 摘要（协调者只读这段即可决策）
- 总计：N 条 | ✅ X | ❌ Y
- 升级风险：列出连续 fail 的 AC ID
- 失败清单（如有）：
  | ID | 标准摘要 | 失败一句话原因 |
```

**Section 2: Detailed Evidence** (for failures only, or all if requested)
```markdown
## 详细证据（仅失败项，按需展开）
<details>
<summary>AC-XX</summary>
期望：...
实际：...
证据（截断至 20 行内的关键片段）：
</details>
```

## Quality Checks

Before submitting report:
- [ ] Every AC has explicit PASS or FAIL judgment
- [ ] All test results are from actual execution (not assumptions)
- [ ] Failed items include specific evidence (test output or code snippet)
- [ ] Summary section is self-contained for quick decisions

## Common Patterns

**AC with no test but correct implementation**: PASS (via code review) with note in observations section

**AC with test but no explicit assertion**: Check if test behavior implicitly validates the requirement

**Flaky/timing-dependent tests**: Note in observations even if PASS

**Implementation risks** (e.g., violates API contract but works): Document in non-blocking observations section

## Output Location

Write report to `.workflow/review-N.md` where N is the review round number.
