# AGENTS.md

This file provides guidance to AI Coding Agent when working with code in this repository.

## General Guidelines

### Think Before Coding
- State assumptions explicitly. If uncertain, ask.
- If multiple interpretations exist, present them -- don't pick silently.
- If a simpler approach exists, say so. Push back when warranted.

### Simplicity First
- No features beyond what was asked. No abstractions for single-use code.
- No speculative "flexibility" or "configurability" that wasn't requested.
- If you write 200 lines and it could be 50, rewrite it.

### Surgical Changes
- Don't "improve" adjacent code, comments, or formatting.
- Don't refactor things that aren't broken. Match existing style.
- Remove imports/variables/functions that YOUR changes made unused; don't remove pre-existing dead code unless asked.
- Every changed line should trace directly to the request.

### Goal-Driven Execution
- Transform tasks into verifiable goals with clear success criteria.
- For multi-step tasks, state a brief plan with verification checks.

### Dependencies and Patterns
- Do NOT introduce new dependencies unless absolutely necessary or explicitly requested. Use what is already in the project.
- Before suggesting a new approach, study and follow existing patterns in the codebase.
- Use derived JPA queries whenever possible; avoid native queries unless truly required.
- Do not inject repositories into controllers; always go through the service layer.
- Use pagination for database queries. Avoid N+1 queries. Avoid complex queries with multiple joins.

## Code Quality

- **Checkstyle**: Google Java Style base; max line length 200; LF line endings; no tabs. Config at `admin-service-api/src/main/resources/checkstyle/project-checks.xml`.
- **ArchUnit** (`ArchUnitTestClassesTest`) enforces: no JUnit 4, no `LocalDate` / `LocalDateTime`, no direct `WebClient` (use `OAuth2WebClient`), and `@PreAuthorize` on every controller endpoint (with an explicit allow-list).
- **JaCoCo**: Code coverage reporting.

## Code Style & Diffs

- **Minimal Diffs**: Do not reformat unrelated code. Changes must be PR-sized and coherent.
- **Comments**: Do NOT write, expand, or reword comments or Javadoc; they are the developer's responsibility. If you think one is warranted, raise it in your response instead of adding it. Preserve existing comments unless the code they describe changes.

## "Ask first" changes

- Adding Maven dependencies / changing dependency versions.
- Changing database migrations / schema behavior.
- Changing security/authz behavior or `@PreAuthorize` rules.
- Privilege self-escalation rules, grant allow-lists, or other product-policy authz beyond wiring an agreed permission string.
- Large refactors or cross-cutting rewrites.
- Renaming public API paths that already ship — align only after an explicit decision.
- Renaming shared Redis key prefixes (`ephemeral-access-grants:v1:…`) that auth-server also reads/writes — only with an explicit cross-repo plan.

## Never do

- Publish to remote Git. Pushing (incl. force-push), deleting remote branches/tags, and opening or merging PRs are developer-only, even when asked for the underlying change. Leave work as local commits or uncommitted changes
- Restore changes the developer reverted. Treat any revert, manual edit, or discard of your edits as the new base and reason forward from it; ask if the intent is unclear
- Commit secrets or credentials (including in test resources)
- Bypass validation or exception standardization (use `CoreServiceAdvice`)
- Use `@Scheduled` for jobs (use Quartz)
- Use raw `WebClient` for external calls (use `OAuth2WebClient`)
- Mock the database in integration tests
- Use JUnit 4
- Use `LocalDateTime` or `LocalDate`
- Leave unused code (DTOs, services, methods) in the codebase — remove it immediately
- Add `@Parameter` annotations directly in controller methods (use `@*OpenApiDoc` annotations instead)
- Use `List` when `Set` is more appropriate (for unique collections)

