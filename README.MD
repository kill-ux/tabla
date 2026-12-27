# Tabla

### Overview

Tabla is a **multi-tenant web platform for cafes and restaurants**. A guest scans a QR code at the table, browses the menu, orders together with the other guests, follows the order live and splits the bill, with no app to install. The kitchen gets a live order screen, and the owner gets a dashboard that shows what sells, when, and what to change.

It is built with **Spring Boot microservices** and an **Angular** frontend, and delivered through a complete **platform and DevOps pipeline** on AWS: infrastructure as code with automated tests and policy checks, GitOps on EKS, observability, security scanning and load testing. The project also produces the **engineering documents** expected from senior engineers (decision records, diagrams, SLOs, runbooks, postmortems).

### The Problem

- Many venues still use paper menus, shout orders across the room and split bills by hand.
- Existing menu apps stop at displaying the menu and do not cover the whole visit.
- Small venues cannot afford heavy restaurant software.

### The Idea

One platform for the whole visit: **reserve, scan, order together, track, split the bill, earn stamps**. Every venue is an independent customer (a tenant), so the product grows one venue at a time and does not need a crowd on day one.

### Role Play

You are the **platform and backend engineer** of a small startup. You design, build, ship and operate Tabla for real venues, keep it reliable during a lunch rush, and document your decisions like a senior engineer.

### Learning Objectives

**Platform and DevOps (core)**
- Provision AWS with **Terraform and Terragrunt** (landing zone, separate dev and prod accounts)
- Test and police infrastructure code with **Terratest, tflint, Checkov and OPA**
- Run the platform on **EKS** with **Helm, Kustomize and ArgoCD** (GitOps)
- Build secure **CI/CD** with image and dependency scanning
- Manage identities and access with **IAM** and pod-level roles, and secrets with **External Secrets**
- Add **observability** with OpenTelemetry, Prometheus and Grafana, plus logs and error tracking
- Practice **FinOps**: budgets, cost dashboards and environment shutdowns

**Java (core)**
- Build multi-tenant **Spring Boot** microservices with clean boundaries
- Secure them with **Keycloak, OAuth2 and OpenID Connect**
- Design events with **Kafka** (idempotent consumers, lag monitoring)
- Tune **PostgreSQL on RDS** (indexes, partitioning) and process data with **Spring Batch**
- Write **JUnit, Mockito and Testcontainers** tests

**Senior and architect practices (selected)**
- Record decisions (ADRs), draw C4 diagrams, define SLOs, write runbooks and postmortems, run a threat model, model cost, and set engineering standards

### Priorities

| Tier | Content |
|---|---|
| 1: excellent | EKS, Terraform and Terragrunt, IaC testing and policy, ArgoCD with Helm and Kustomize, CI/CD with scanning, IAM and secrets, observability, FinOps; Spring Boot, Keycloak, Kafka, Spring Batch, PostgreSQL tuning, Testcontainers |
| 2: keep small | Log search (ELK), Sentry, help assistant, loyalty, focused k6 load scenarios |
| 3: deferred | Offline progressive web app, thermal printer, WhatsApp integration, canary releases, multi-branch API |

### Users and Roles

| Role | What they do |
|---|---|
| Guest | Scans the QR code, orders, pays their share, collects stamps |
| Waiter | Sees table status, handles requests, closes bills |
| Kitchen / Bar | Sees and updates the orders for their station |
| Owner | Manages menu, prices, staff, plans, reports |
| Platform admin | Manages venues, plans and platform health |

### Features in Detail

#### 1. Digital menu and QR codes
- Owners create categories and dishes with photos, prices, tags and **structured allergen tags**. One QR code per table.
- Menu in Arabic (right-to-left), French and English, with draft translations the owner can edit.
- Done when: a guest opens the menu in any of the three languages from a table QR code.

#### 2. Shared table cart
- Everyone at the table scans the same QR code and adds items to one live cart (WebSockets).
- Done when: two phones see each other's changes in under a second.

#### 3. Orders and live tracking
- The cart becomes an order with statuses: received, preparing, ready, served. Guests see updates live.
- Done when: a status change in the kitchen reaches guests without refreshing.

#### 4. Kitchen and bar screens
- Orders are routed by station with a preparation timer.
- Done when: a mixed order appears on the right screens and each station marks its own items.

#### 5. Split the bill and payments
- Each guest selects their own items (or an equal share) and pays their part. The bill closes when every part is paid.
- Default is pay at the counter or cash. Online payment uses a provider's **test mode only**, with verified, idempotent webhooks.
- Done when: a duplicated webhook never marks a bill as paid twice, and a split bill balances to zero.

#### 6. Reservations and waitlist
- Guests book a table for a time slot or join a waitlist with an estimated wait.
- Done when: two guests cannot book the same table and slot, even under concurrent requests.

#### 7. Loyalty and notifications
- Digital stamps tied to a phone number, with a reward after a set number of visits. Reminders and receipts by email or SMS.
- Done when: stamps are added once per paid bill and a reward is redeemable once.

#### 8. Smart stock
- Owners set stock per dish. A sold-out dish disappears from open menus and the owner gets a low-stock alert.

#### 9. Analytics and reports
- Dashboard with best sellers, peak hours, table turnover and slow dishes.
- Nightly and monthly reports from Spring Batch (PDF and CSV).
- Done when: a report over a large seeded dataset finishes within an agreed time.

#### 10. Help assistant
- A small chat widget explaining the platform to owners and guests, using retrieval over the project's own help pages.
- It never gives allergen guarantees: allergens come only from the structured tags. Rate limited per user.

#### 11. Multi-tenancy and plans
- Every record belongs to a venue. A user of one venue can never read another venue's data.
- Plans: **Free** (menu, QR, limited orders), **Pro** (live orders, kitchen screen, shared cart, split bill, analytics), **Business** (multiple branches, reservations, loyalty).
- Done when: automated tests prove that a user of venue A gets nothing from venue B.

### Architecture

```
Angular app (guest / staff / owner)
              |
   API Gateway (Spring Cloud Gateway)  <--  Keycloak (OIDC)
              |
 venue-menu | orders | billing | engagement | analytics | assistant
              |
 PostgreSQL (RDS)    Redis    Kafka    S3
```

| Service | Responsibility | Data |
|---|---|---|
| gateway | Routing, token validation, rate limiting | none |
| venue-menu | Venues, tables, menus, dishes, stock | PostgreSQL, S3 |
| orders | Carts, orders, statuses, real-time updates | PostgreSQL, Redis |
| billing | Bills, split logic, payments, webhooks | PostgreSQL |
| engagement | Reservations, waitlist, loyalty, notifications | PostgreSQL, Kafka consumer |
| analytics | Event aggregation, Spring Batch reports | PostgreSQL |
| assistant | Help chat with retrieval over help pages | text index |

Kafka topics: `order.placed`, `order.status-changed`, `bill.paid`, `reservation.created`, `loyalty.stamp-added`, `stock.low`.

Tenancy rule: every table carries a `venue_id`, and every query is filtered by it. Keycloak runs as a deployed product, not as code you write.

### Tools and Technologies

| Category | Tools |
|---|---|
| Backend | Java 17+, Spring Boot, Spring Security, Spring Data JPA, Spring Cloud Gateway, Spring Batch, Spring AI |
| Frontend | Angular, TypeScript, WebSockets |
| Data | PostgreSQL (RDS), Redis, S3 |
| Messaging | Kafka |
| Identity | Keycloak (OAuth2, OpenID Connect) |
| AI | Spring AI, Ollama |
| Testing | JUnit, Mockito, Testcontainers, Jasmine and Karma, k6 |
| CI/CD | GitHub Actions, ArgoCD |
| Infrastructure as Code | Terraform, Terragrunt |
| IaC testing and policy | Terratest, tflint, Checkov, OPA |
| Containers and orchestration | Docker, Docker Compose, Kubernetes (EKS), Helm, Kustomize |
| Observability | OpenTelemetry, Prometheus, Grafana, ELK, Sentry |
| Security | Trivy, SonarQube, Snyk, External Secrets with AWS Secrets Manager |
| Cloud | AWS: IAM, VPC, EKS, RDS, S3, Route 53, CloudWatch |
| Cost | AWS Budgets and Cost Explorer dashboards |

### Documentation of New Tools

For each tool: what it is, why it is here, how it is used.

#### Amazon EKS
- Managed Kubernetes control plane on AWS. Runs every service in dev and prod namespaces.
- Learn: node groups, ingress, autoscaling, pod-level IAM roles.

#### Helm and Kustomize
- Helm packages each service as a templated chart. Kustomize patches manifests per environment (replicas, resources, hosts) with dev and prod overlays.

#### ArgoCD
- GitOps controller: Git is the source of truth for the cluster, and ArgoCD syncs changes automatically.

#### Keycloak
- Open-source identity server. Handles login, roles (guest, waiter, kitchen, owner) and tenant claims. The gateway validates the tokens.

#### Spring Batch
- Framework for large, restartable batch jobs. Produces nightly and monthly reports and bulk menu imports.

#### Testcontainers
- Starts real PostgreSQL, Kafka and Redis in Docker during tests, so integration tests do not rely on mocks.

#### k6
- Load testing with JavaScript scripts. Simulates a lunch rush and measures the database before and after tuning.

#### OpenTelemetry
- Vendor-neutral traces, metrics and logs. One order can be followed across all services.

#### Prometheus and Grafana
- Metrics and dashboards: latency, error rate, orders per minute, Kafka lag, and alert rules tied to the SLOs.

#### ELK stack and Sentry
- ELK (Elasticsearch, Logstash, Kibana): central log search correlated by trace ID.
- Sentry: error tracking for the Angular app and the services. Both stay small in scope.

#### Terraform and Terragrunt
- Infrastructure as code, with Terragrunt keeping environments DRY. Landing zone, VPC, EKS, RDS, S3, Route 53 and IAM across dev and prod accounts.

#### Terratest, tflint, Checkov, OPA
- Terratest: automated tests that create and destroy real infrastructure. tflint: lints Terraform. Checkov: scans for insecure configuration. OPA: policy rules (for example, no public database).
- All four run in the infrastructure pipeline.

#### External Secrets with AWS Secrets Manager
- Syncs secrets from AWS into Kubernetes, so no secret lives in Git.

#### RDS PostgreSQL tuning
- Indexes, monthly partitioning of the orders table, query plans with `EXPLAIN ANALYZE`. Measured with k6 before and after.

#### Spring AI and Ollama
- Spring AI abstracts models and retrieval. Ollama runs open models locally or on the cluster. A free-tier API is the fallback.

### Engineering Deliverables

These documents are part of the project, not extras.

| Deliverable | Content |
|---|---|
| Architecture decision records | One page each: microservices versus modular monolith, Kafka, Keycloak, EKS versus ECS, RDS versus self-hosted PostgreSQL |
| C4 diagrams | System context, containers, deployment |
| SLOs and alerts | Example: 99.5% of orders reach the kitchen screen within 2 seconds; alert on error budget burn |
| Runbooks and postmortems | Two simulated incidents (failed deployment, Kafka lag spike), each with a blameless postmortem |
| Threat model | STRIDE review of payment webhooks, tenant isolation and token handling |
| Cost model | Monthly estimate per environment, budgets and alerts |
| Engineering standards | PR template, code review checklist, branch strategy, contribution guide |

### Instructions

#### Phase 1 - Core menu and orders
- Multi-tenant venues, menus, QR codes, orders, kitchen screen.
- Docker Compose locally. CI pipeline: build, unit tests, Testcontainers integration tests, image scan.

#### Phase 2 - Platform and real-time table
- Terraform and Terragrunt landing zone, EKS, Helm, Kustomize, ArgoCD.
- Shared cart, live tracking, split bill, test-mode payments, Keycloak.
- IaC tests and policy checks in the infrastructure pipeline.

#### Phase 3 - Data and scale
- Engagement and analytics services, Kafka events, Spring Batch reports.
- Move to RDS, add indexes and partitions, run k6 load tests with before-and-after results.

#### Phase 4 - Operate it like production
- Observability, alerts tied to SLOs, Sentry, central logs, External Secrets, cost dashboards.
- Add the help assistant. Write runbooks, run two incidents and publish postmortems.
- Finish the engineering deliverables, then run a pilot with a real venue.

### Constraints

- The pipeline must automate **build, test, scan and deploy**. A failure in any stage stops it.
- No secret is ever committed to Git.
- Every service exposes health checks and metrics.
- Tenant isolation is covered by automated tests.
- Payments stay in **test mode** until real provider options are verified.
- Allergen data is structured. The assistant never states allergen guarantees.
- Infrastructure is destroyed when not in use, to control cost.

### Evaluation

- Automation: one commit leads to a tested, scanned and deployed release.
- Testing: unit, integration and load tests with documented results.
- Architecture: clear service boundaries, events and tenant isolation.
- Infrastructure: reproducible Terraform with tests and policy checks.
- Operations: dashboards, SLO alerts, runbooks and postmortems.
- Security: login, roles, secrets, scans, threat model.
- Documentation: ADRs, diagrams, tool notes and this README.
- Real use: at least one venue using it, with feedback recorded.

### Bonus Features

- Offline-capable progressive web app
- Takeaway and delivery ordering
- Canary releases with Argo Rollouts
- Thermal printer support for kitchen tickets
- WhatsApp receipts and reminders
- Multi-branch management and a venue API

### Resources

- [Spring Boot](https://docs.spring.io/spring-boot/), [Spring Security](https://docs.spring.io/spring-security/reference/), [Spring Batch](https://docs.spring.io/spring-batch/reference/) and [Spring AI](https://docs.spring.io/spring-ai/reference/)
- [Apache Kafka](https://kafka.apache.org/documentation/) and [Keycloak](https://www.keycloak.org/documentation)
- [Testcontainers for Java](https://java.testcontainers.org/) and [k6](https://grafana.com/docs/k6/latest/)
- [Amazon EKS](https://docs.aws.amazon.com/eks/) and [Amazon RDS for PostgreSQL](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/CHAP_PostgreSQL.html)
- [Helm](https://helm.sh/docs/), [Kustomize](https://kubectl.docs.kubernetes.io/references/kustomize/) and [ArgoCD](https://argo-cd.readthedocs.io/)
- [Terraform](https://developer.hashicorp.com/terraform/docs), [Terragrunt](https://terragrunt.gruntwork.io/docs/), [Terratest](https://terratest.gruntwork.io/docs/), [tflint](https://github.com/terraform-linters/tflint), [Checkov](https://www.checkov.io/) and [OPA](https://www.openpolicyagent.org/docs/latest/)
- [OpenTelemetry](https://opentelemetry.io/docs/), [Prometheus](https://prometheus.io/docs/), [Grafana](https://grafana.com/docs/), [Elastic](https://www.elastic.co/guide/index.html) and [Sentry](https://docs.sentry.io/)
- [External Secrets Operator](https://external-secrets.io/), [Trivy](https://trivy.dev/docs/) and [GitHub Actions](https://docs.github.com/actions)
- [C4 model](https://c4model.com/) and [Architecture decision records](https://adr.github.io/)