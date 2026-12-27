# Contributing to Tabla

## Branch Strategy (Trunk-Based with Short-Lived Branches)
- `main`: always deployable and protected. Direct pushes are blocked.
- Feature branches: `feat/<scope>-<short-name>` (e.g., `feat/venue-menu-qr`)
- Fixes: `fix/<scope>-<short-name>` (e.g., `fix/orders-status-enum`)
- Infra/CI: `infra/<short-name>` or `ci/<short-name>`
- Docs/ADRs: `docs/<short-name>`

Merge rule: every change enters `main` via a Pull Request with passing CI checks (build, unit tests, integration tests, image scan).

## Commit Convention (Conventional Commits)
Format: `<type>(<scope>): <short imperative summary>`

Types: `feat`, `fix`, `refactor`, `test`, `ci`, `infra`, `docs`, `chore`

Examples:
- `feat(venue-menu): add structured allergen tags to dish entity`
- `test(orders): add tenant isolation test with Testcontainers`
- `ci(github): add Trivy scan stage to backend workflow`
- `docs(adr): add ADR-001 microservices vs modular monolith`

## Code Review Checklist
- [ ] Every database query and endpoint enforces `venue_id` tenant isolation.
- [ ] No secrets, tokens, or credentials committed.
- [ ] Unit and integration tests cover the new behavior.
- [ ] Health checks and metrics endpoints remain intact.