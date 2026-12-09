# Gym App — Agent Guide

## Stack

Spring Boot 4.1.2, Java 21, Maven wrapper (`./mvnw`). Enforcer requires Maven >= 3.9.6 and JDK 21.
Hexagonal/DDD. Ten feature modules under `features/`: `audit`, `auth`, `backup`, `comments`, `current`, `customer`, `metrics`, `notification`, `subscription`, `user`. REST only; external SPA at `http://localhost:5173`. There is no README — `HELP.md` is generated and gitignored.

## Commands

| Action | Command |
|---|---|
| Dev infrastructure | `make dev-build` (build/start) or `make dev-up` |
| Dev logs / stop / down | `make dev-logs`, `make dev-stop`, `make dev-down` |
| Prod full stack | `make prod-build` |
| Package (skip tests) | `./mvnw clean package -Dmaven.test.skip=true` |
| Unit tests | `./mvnw test -Dspotless.check.skip=true` |
| Single test | `./mvnw test -Dspotless.check.skip=true -Dtest=JwtUtilsTest` |
| Format | `./mvnw spotless:apply` (repo-wide) |

- **Dev compose has no backend service.** `make dev-*` starts only PostgreSQL, Redis, and MongoDB. Run the app from the IDE or with `./mvnw spring-boot:run` against those containers. `make prod-build` builds the backend image and starts the full stack.
- `make dev-build` / `prod-build` need `.env.dev` / (`.env` + `.env.prod`); prod also needs `secrets/*.txt` (see `docker-compose.prod.yaml`). `make dev-down-vol` / `clean-dev` wipes the database volumes.
- **Spotless is bound to `validate`**, so `test`/`package` fail before compiling if formatting is off. The current tree is not Spotless-clean; use `-Dspotless.check.skip=true` for targeted work and avoid `spotless:apply` unless a repo-wide reformat is intended.
- Checkstyle also runs at `validate` (`google_checks.xml`); the code currently has 0 violations (warnings only).
- **Do not run `./mvnw verify` casually.** It runs failsafe, JaCoCo gates, SpotBugs, and binds Spring Boot `start`/`stop` to pre/post-integration-test, so it needs the real environment/services. There are no `*IT` tests today.
- JaCoCo at `verify` requires 60% line / 50% branch; SpotBugs runs at `verify` with `threshold=High`.
- CI (`.github/workflows/test.yml`) runs `mvn -B test` on push/PR to `main` when `src/main`, `src/test`, or `pom.xml` change.

## Testing

- JUnit 5 + Mockito. No `@SpringBootTest` and no integration tests; repositories are mocked.
- Service tests: `@ExtendWith(MockitoExtension.class)` + `@Mock` / `@InjectMocks`.
- Controller tests: use Boot 4 imports `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` / `AutoConfigureMockMvc`; exclude `CustomAuthorizationFilter`; add `@AutoConfigureMockMvc(addFilters = false)`; `@Import({GlobalExceptionHandler.class, TestConfig.class, TestValidationConfig.class})`; `@ImportAutoConfiguration(ValidationAutoConfiguration.class)`. Use `@MockitoBean`, not the removed `@MockBean`.
- With filters disabled, MockMvc passes `Authentication == null`; stub/verify auth parameters with `any()`, not `any(Authentication.class)`.
- Shared CSV fixtures live in `src/test/java/config/TestDataSource.java`; test-only beans in `config/TestConfig` and `config/TestValidationConfig`.
- **Current blocker:** `SubscriptionAdministrationControllerTest` imports the removed `...infrastructure.notification.service.SubscriptionNotificationAppService`, so `testCompile` fails for the whole suite (even with `-Dtest=...`) until that test is fixed.

## Databases and Redis

- PostgreSQL is the primary JPA store; MongoDB stores audit logs (`utilities_db`); Redis handles cache, tokens/blacklist, rate limiting, blocking lists, notifications, and locks.
- `MongoAutoConfiguration` is excluded in `GymAppApplication`; MongoDB is configured manually in `MongoConfig`.
- Redis logical DBs: 0 cache, 1 tokens/blacklist, 2 rate limiting, 3 blocking, 4 notifications, 5 locks. Jedis `StringRedisTemplate` beans are defined in `RedisConfig`.
- Dev uses `ddl-auto=create` (schema and seed data are recreated on restart); prod uses `update`.

## Profiles and configuration

- `dev` is the default profile; `prod` is the deployment profile.
- `application.properties` imports `optional:file:.env[.properties]`; `application-dev.properties` imports `.env.dev`; `application-prod.properties` imports `configtree:/run/secrets/` and `.env.prod`.
- `.env*` and `secrets/` are gitignored.
- Dev seeding is `InitConfig` (`@Profile("dev")`, `CommandLineRunner` beans ordered by `@Priority`); it creates admin/user plus 20 demo customers/subscriptions/payments.
- Scheduler: daily notification cron `0 15 0 * * *` (`America/Mexico_City`); Stripe reconciliation every 300000 ms.

## Architecture

```
com.jame.dev.gymApp
├── application/          shared contracts, DTOs, services
├── domain/               BaseEntity, generic exceptions, CustomJpaRepository
├── features/             audit, auth, backup, comments, current, customer,
│                         metrics, notification, subscription, user
├── infrastructure/       config, cache, web, annotations, properties, security
└── presentation/         GlobalExceptionHandler, ApiErrorResponse
```

Each feature follows `api/` (controllers, request/response) → `application/` (ports, use cases, services, mappers) → `domain/` (entities, repositories, events) → `infrastructure/` (adapters, persistence, security, listeners).

- `audit` is cross-cutting: an AOP aspect publishes audit events that are persisted to MongoDB.
- `backup` shells out to `pg_dump`/`pg_restore`; the prod image installs `postgresql-client`.
- `comments` uses OpenAI moderation (`OffenseTextFilter`).
- `current` exposes the authenticated user's overview/user info.
- `subscription` is the core domain: memberships, periods, payments, Stripe checkout/webhooks.
- Async listeners use `@Async("taskExecutor")` / `@Async("mailExecutor")`; subscription mutations publish `@TransactionalEventListener(..., AFTER_COMMIT)` events.

## API and security

- Public: `/auth/**`, OAuth2 routes, `/error`, `/favicon.ico`, and `POST /app/v1/checkout/webhook/stripe`. Dev also permits `/public/**`.
- Everything else is authenticated; admin routes live under `/app/v1/administration/**` and use `@PreAuthorize("hasRole('ADMIN')")`.
- API versions are `/app/v1/**` and `/app/v2/**`; some controllers use `${app.context-path.v1}` / `${app.context-path.v2}` properties while others hardcode the path — check the actual mapping before adding routes.
- `@EnableMethodSecurity` is active. Security is stateless JWT via `CustomAuthorizationFilter`, plus OAuth2 (Google/Facebook) and Redis-backed sessions/rate limits.

## Constraints

- Package name is `com.jame.dev.gymApp` (not `gym-app`).
- No Liquibase/Flyway — schema is managed solely by Hibernate `ddl-auto`.
- No static resources or templates.
- Custom validators live in `infrastructure/annotation` (`@EmailValid`, `@Minimum`, `@PositiveNum`, `@SortPropertyValid`, `@NoAdminRole`, `@NotEmptyNull`, `@NotNullObject`).
- `@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)` in `AppConfig`; page responses use `PageDto`/`SliceDto`.
- Virtual threads are enabled (`spring.threads.virtual.enabled=true`).
- MapStruct and Lombok are annotation processors configured in `pom.xml`; regenerate through Maven/IDE annotation processing after adding mappers/DTOs.

## Pull request process

Follow this workflow when opening a PR (`gh` is not installed; use `git` + the GitHub MCP server):

1. **Inspect the change against `main` first.** Run `git diff main --stat` and review the full `git diff main` before staging anything.
2. **Stage explicitly, never blindly.** Prefer `git add <files changed>`. Avoid `git add .` / `git add -A` unless the user explicitly asks — staging only the intended files is safer.
3. **Ask the user for the commit message.** Do not invent it. You may suggest one in repo style (imperative, `refactor:`/`feat:`/`fix:` prefix), but use exactly what the user provides.
4. **Push, then open the PR.** `git push -u origin <branch>` (set upstream on first push), then call `tools.github.create_pull_request` (owner `jame-dev13`, repo `GymAdmin`, base `main`).

### PR description structure

- **Description** — what the PR introduces / its purpose.
- **Main Changes** — the most relevant, substantive changes.
- **Minimal Changes** — formatting, typos, style, whitespace only.
- **Notes** — future improvements/key decisions, only product-related.

> If the PR does not contain several distinct changes, collapse `Main Changes` + `Minimal Changes` into a single **`Changes`** section.
