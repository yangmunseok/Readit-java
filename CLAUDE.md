# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Readit is a book search, library availability and review site: a Spring Boot 4 (Java 25, Maven) JSON API that also serves
a React front end. User-facing messages are in Korean.

## Commands

```bash
./mvnw spring-boot:run                                  # dev profile, local MySQL (readit_db)
./mvnw clean package -DskipTests
./mvnw test
./mvnw test -Dtest=ReviewTest                           # one class
./mvnw test -Dtest=ReviewTest#checkCommenter            # one method
```

React front end (`frontend/`, Node 24):

```bash
npm run dev      # http://localhost:5173, proxies /api and login to Spring Boot on 8080
npm run lint
npm test         # one file: npx vitest run src/lib/api.test.ts
npm run build    # writes to src/main/resources/static/app (git-ignored; Docker builds it itself)
```

No linter is configured for Java. CI (`.github/workflows/test.yml`) runs every test except `ReaditTests`; the Docker build skips tests.

### Environment variables

`application.properties` has `${...}` placeholders without defaults (OAuth clients, API keys, DB credentials), so both
the app and the tests need them set. The variable names are in the git-ignored `.env`, which nothing in the project
loads: export it or use the IDE run configuration.

- Dummy values are enough for most tests. `ReaditTests` calls the live Kakao and Data4Library APIs, so it needs real
  keys.
- `KAKAO_OAUTH_CLIENT_ID` is also used as the Kakao book search API key.
- Starting the app needs network access, because the Kakao OIDC `issuer-uri` is resolved then. The test properties list the
  Kakao endpoints instead, so tests (except `ReaditTests`) run offline; do not add an `issuer-uri` there.

### Profiles

- `SPRING_PROFILES_ACTIVE` selects the profile; do not set `spring.profiles.active` in a properties file. Without it the
  app uses `dev` (MySQL). The `Dockerfile` sets `prod` (PostgreSQL). Schema comes from `ddl-auto=update`; there are no
  migrations.
- Tests of one module live in its package and use `@ModuleTest`, which starts only that module and `common` (Spring Modulith's
  `@ApplicationModuleTest`). Replace beans of other modules with `@MockitoBean`, never use their `internal` package, and
  log in with `LoginAs.loginAs(id, nickname)`. `SecurityConfig` belongs to `user`, so elsewhere Spring Boot's default security
  applies: test access rules, and behaviour that needs several modules, in `AppIntegrationTest` in the root package. Tests
  of the whole app mock the external API clients, not the services.
- Other Spring context tests need `@ActiveProfiles("test")`; `@ModuleTest` includes it. The profile selects `CSVPopularBookProvider` (CSV files in
  `src/test/resources/csv`) over the API-backed `Data4LibraryPopularBookProvider`.
- `src/test/resources/application.properties` configures H2 and replaces the main file rather than merging with it, so
  new properties must be added to both.

## Architecture

**Modules** are the direct subpackages of `org.spring.createa.demoproject`, one per thing a user does, not one per table:

- `user`: accounts, login and the security configuration. Depends on no other module, and none depends on it.
- `catalog`: finding books: search, details, popular books and similar books. Depends on no other module.
- `library`: libraries holding a book. Depends on no other module and has no public API.
- `review`: reviews and likes. Depends on no other module and has no public API. The table and the URL keep the old name
  `comments`.
- `recommendation`: records which books each user viewed and recommends from the latest 10. Depends on `catalog` only and has no
  public API.
- `common`: annotations for controllers (`@Isbn13`, `@LoginUserId`), API error handling and the HTTP client setup. A shared
  module (`@Modulithic` on `Readit`): every module may use it without declaring it, and module tests always start it. Keep
  business code and events out.
- `web`: the addresses of the React pages and the error page. Depends on no other module, and no module may depend on it.

`ModularityTest` enforces these rules with Spring Modulith. Each module declares the modules it may use in its
`package-info.java` (`allowedDependencies`); a new module needs one too.

A module's root package is its public API; other modules must not use its `internal` package. Put a type there only when another
module uses it, never for a test: module tests live in the package of the class they test. An endpoint lives
in the module whose job it is, even if it needs another module's data. When one module only has to react to
another, publish an event: `catalog` publishes `BookViewed` when a logged-in user opens a book, and `recommendation` records it. The
listener is a plain `@EventListener`, because `@ApplicationModuleListener` is silently skipped when the publisher has no
transaction. Books are identified across modules by
`isbn13`.

Planned: a `price` module that crawls bookstore pages for the lowest price. It should take an `isbn13`, depend on no other
module, and serve its own endpoint for the book page.

**Book data is not stored locally.** Books come from external APIs as `Book`, and only `User`, `Review` and
`ViewedBook` are persisted. They reference books by `isbn13` string, with no foreign key. `catalog.internal.popular.Category` holds the
Korean category labels; `Data4LibraryPopularBookProvider` maps them to KDC codes.

**External APIs** are declarative `@HttpExchange` interfaces registered by the module that uses them through
`@ImportHttpServices`; `common.HttpClientConfig` configures them all. The services are split by what the
caller needs, not by provider, so a source can change without touching callers:

- `BookSearchService`: search (Kakao) and details of one book (Data4Library, 도서관 정보나루).
- `LibraryService` (in `library`): libraries holding a book (Data4Library).
- `SimilarBookService`: books similar to the given ones (Data4Library). The only public one; `recommendation.internal.RecommendationService` feeds it the
  user's history.
- `PopularBookService`: popular books per category. The criterion belongs to the `PopularBookProvider`, currently the 100
  most loaned books (Data4Library); the React pages describe that criterion and show `ranking`.

Response records in `catalog.internal` convert each API's shape to `Book`, whose fields are ready to show;
keep an API's own field names inside `catalog.internal.client`, which has one package per provider. All Data4Library endpoints for books share `Data4LibraryBook`. Data4Library sends HTML-escaped text (`&lt;`,
`&middot;`); the client's JSON converter unescapes every string (`HtmlUnescapingDeserializer`), so do not unescape again.
Its `bookname` joins title, subtitle and English title with library punctuation, which `CatalogTitle` splits;
`Data4LibraryBook` also appends the volume number, which tells the books of a series apart. `CatalogAuthors` unifies how
libraries write `authors`.

**Popular books cache:** `PopularBookServiceImpl` reads the Caffeine `LoadingCache<Category, List<Book>>` bean in
`catalog.internal.popular`, which loads through `PopularBookProvider`. A `CommandLineRunner` fills every category at startup; one that
fails is logged and loaded again on first use. Search results are not cached.

**Authentication:** form login and OIDC (Google, Kakao) both produce a `UserPrincipal` wrapping the `User` entity.
The form login filter handles `POST /api/login` (form-encoded, not JSON): 204, or 401 with a `ProblemDetail`. A failed OIDC
login redirects to `/login?error=<code>`; `LoginPage` turns the code into a message.
`CustomOidcUserService` registers OIDC users on first login. They are found by email and provider, so a login without an
email is refused; a missing or taken name gets a number added (Kakao is not asked for the nickname).
Pages and reading books or reviews are public; writing reviews, likes and recommendations need a login. `SecurityConfig` lists
the public `/api/**` endpoints, so a new one needs a login by default. Everything outside `/api/**` is public: never return
user data there.

**The logged-in user:** the `User` entity (password hash, email) stays inside `user.internal`. Controllers take
`@LoginUserId int userId`, or `Integer` on public endpoints, where it is null without a login. It lives in `common` and reads only
the id of the principal, so a module needs no dependency on `user` for it. `@LoginUserName` gives the nickname; never use `Principal.getName()`,
which is the provider's account id after an OIDC login. Pass the id on to services; do not read
`SecurityContextHolder` there. Do not bind request data to an entity or to anything
kept in the session; `UserBindingTest` covers this, so extend it when adding handlers.

- `review` stores plain user ids and the name the writer had then. A feature for changing names must publish an event so that
  `review` can update them. `ReviewService` returns `ReviewView`, whose
  `liked` and `mine` depend on the viewer.
- `recommendation` stores one `viewed_books` row per user and book, also by plain user id.

`POST /api/signup` binds to `RegisterRequestBody`, not `User`: binding the entity would let a request supply an existing `id`
and overwrite that account.

**JSON API (`/api/**`):** used by the React front end. Each module
serves its own `*ApiController`.

- Without a login it answers 401 with no body instead of redirecting; `api.ts` goes to `/login` only for those. `/api/csrf`,
  `/api/signup` and `/api/login` work without one. Writes need the token from `GET /api/csrf` in the header it names.
- Errors are `ProblemDetail` JSON, whose `detail` is a Korean message for the user where the app sets one
  (`ApiExceptionHandler`, which applies only to `@RestController`).
- Take ISBNs as `@Isbn13 String`, which rejects anything but 13 digits before an external API is called.
- Return `Book`, or a record made for the response such as `ReviewView`, never an entity or a type from `catalog.internal.client`. The fields of `Book` are the JSON
  the React front end reads.

**React front end:** to add a page, add its route in `frontend/src/App.tsx` and forward the same URL in `web.SpaController`.

- For an error on a browser request, `web.SpaErrorViewResolver` keeps the status and returns the React app with
  `<meta name="error-status">`, which makes `App` show `ErrorPage`. Tests use the stand-in
  `src/test/resources/static/app/index.html`, so they do not need a front-end build.
- `pages/` only composes; API calls and domain components live in `features/<module>/`, named after the backend modules.
- Call the backend only through `lib/api.ts`. It adds the CSRF token, goes to `/login` on 401, and throws `ApiError`, whose
  `message` can be shown to the user.
- `useMe()` gives `null` without a login and `undefined` while loading. Link to the login page with `LoginLink`, which brings
  the user back afterwards (`lib/returnPath.ts`; OIDC logins return through `/login/success`).
- Read `frontend/DESIGN.md` before creating or restyling a page; every page follows it.
- `components/ui/` holds shadcn/ui components (`npx shadcn@latest add <name>`). Colours, radius and fonts are set in
  `index.css`.
