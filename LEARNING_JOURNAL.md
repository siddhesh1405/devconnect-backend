# Learning Journal

## 2026-12-20 — Spring Boot checkpoint 1

Minimal skeleton created and build/startup verified. Explain pom.xml first (project identity, Boot parent, Java version, Web MVC dependency, packaging plugin), then Java startup file, resources/application.properties and .gitignore. No controller, persistence or complete task generated. Next learner step: inspect pom.xml before implementing a route.

## 2026-12-20 — Validation at the boundary

On request, provided solutions for both exercises. Signup checks required before per-field rules, gathers errors without early return, and uses exact exercise messages; assumes missing means undefined/null/empty string, with whitespace-only text treated as missing. Quantity checks string type and ASCII digits before conversion, then inclusive 1..100 bounds. Browser tests not confirmed; screenshot does not specify arbitrary non-string email/name policy.

Two browser exercises supplied, not attempted yet: validateSignup(body) collects one applicable error per field across email/age/name and returns {ok:true} or {ok:false,fields:{...}} with exact provided messages. Email required/contains @; age required/number/at least 18; name required/max 50 characters. Missing-value conventions and non-string email/name handling not fully specified in screenshot. parseQuantity(raw) accepts only strings of digits representing 1..100, otherwise null; whitespace, decimals, signs, numbers rather than strings, missing/empty and out-of-range values are invalid. Explain specification and examples first; no solution/tests yet.

Lesson questions discussed: (1) C, returning only the first validation failure forces repeated submissions; (2) B is intended, silently ignored misspelled quantity loses intent, though properly enforced required-field validation would instead reject missing quantity; (3) B is intended for unhandled database violations, but 500/stack-trace exposure is not inevitable. Validate early for field-specific feedback and retain database constraints. No quiz selections/results confirmed.

Status: lesson supplied, conceptual explanation beginning; no implementation or mastery confirmed.

Topics: validate request shape before semantic rules; field-specific errors; collect independent failures safely; choose unknown-field policy; avoid accidental coercion; cap field/array sizes; keep database constraints as additional enforcement. Short-link checks: JSON object, required url, string type, nonempty/bounded value, valid allowed HTTP(S) URL with hostname before storage. Exact URL limits/policy not chosen.

Precision: boundary validation does not eliminate business-rule/authorisation checks or database concurrency constraints. Database constraint violations need not produce 500/stack traces; known conflicts can be mapped to safe 4xx responses. Field limits commonly use 400 per brief, while whole-request size rejection may use 413. Collecting all errors does not mean applying string/semantic checks to missing or incorrectly typed values.

Current explanation: compare shape (presence/type) with meaning (valid URL), reject early with useful field errors, retain constraints as safety net. Reading-first preference remains in force.

## 2026-12-20 — First practical task: short-link service

User supplied task screenshot confirming brief B and Not started status. Explained create/follow/statistics behaviour, validation-before-storage, unknown code 404, repeated URL reuses result, and deliberate 301/302 decision. Next learning step is read "Validation at the boundary" before implementation, per dashboard and learner's reading-first preference. No project code created or submission performed.

## 2026-12-20 — Submission-quality questions

Screenshot supplied three questions (context/result not confirmed). Intended answers: complete small bookmark service over incomplete large platform; realistic seeded data reveals performance/pagination/query issues that tiny demos hide; committed secret is the listed outright-failure condition. Nuance: N+1 query counts and pagination logic can be demonstrated with few rows, but larger data makes scaling costs meaningful. Do not interpret red outline as confirmed incorrect answer without result text. No assessment score supplied.

## 2026-12-20 — Baseline assessment started

Question 25 discussed: exceeding a caller's rate limit corresponds to 429 Too Many Requests, optionally with Retry-After guidance. All 25 shown questions have now received assisted explanations; submission, score and independent mastery remain unconfirmed.

Questions 22–24 discussed: use an established salted password-hashing scheme such as Argon2id (bcrypt also appears in the answer), rather than reversible password storage or a general-purpose hash alone; an email index supports selective equality lookups; exponential backoff increases retry delays and jitter spreads clients' retry times to reduce synchronised retry bursts. No selections or results confirmed.

Questions 19–21 discussed: missing authentication on a protected operation corresponds to 401; indexes consume storage and add maintenance overhead to writes; parameterised queries separate SQL structure from bound values and are the primary SQL-injection prevention measure for values. Least-privilege database access is additional defence, not a substitute. No selections or results confirmed.

Questions 16–18 discussed: queued asynchronous work typically returns 202 Accepted plus a job/status reference, which does not guarantee completion; Retry-After indicates a delay in seconds or HTTP date for another attempt; authenticated access to someone else's private resource should be denied with 403 or deliberately concealed using 404, rather than 401. No selections or results confirmed.

Questions 13–15 discussed: deploy secrets through runtime injection using environment variables or a secret manager, not source/frontend; rapid retries amplify load on a struggling dependency, so bounded retries need backoff and often jitter; POST is not inherently idempotent, unlike GET, PUT and DELETE, although a POST endpoint can implement retry safety. No selections or results confirmed.

Questions 10–12 discussed: authentication establishes identity; authorisation determines allowed actions/resources. Server-side input validation is required because callers can bypass the frontend. Idempotency keys identify repeated attempts of an operation so the server can reuse its first result rather than duplicate effects; they are not encryption or signatures. No selections or results confirmed.

Questions 7–9 discussed: deep OFFSET requires processing/skipping preceding matching rows; expand/migrate/contract adds new column, keeps writes compatible, backfills existing data, migrates readers and removes old column after old consumers are retired; failed-request logs should include request ID, route, status and duration without passwords/secrets. No selections or results confirmed.

Questions 4–6 discussed: malformed JSON corresponds to 400; intended versioning option is explicit contract/routing/cache distinction, with caveats that query versioning is valid and header versioning requires correct cache variation; cursor/keyset pagination avoids offset shifting from inserts with stable ordering and a unique tie-breaker, not an unconditional guarantee under changing sort values. No answer selections or results confirmed.

Screenshot shows first three questions; no selections/submission/result confirmed. Discussed timeout bounding waits on slow dependencies, idempotency as same intended state after repeats (not same response), and keeping internal exception details out of public 500 responses while logging securely server-side. Assistance given; do not treat as evidence of independent mastery.

## 2026-12-20 — Designing resources and URLs

Status: lesson supplied; starting conceptual explanation, no code or exercises assigned.

### Topics to discuss progressively

- Paths identify resources; methods express the operation. Example: GET /users/42 reads, DELETE /users/42 deletes.
- Consistent plural collection names: /orders and /orders/{id}.
- Nesting expresses meaningful relationships; shallow paths are a guideline, not an HTTP restriction. A unique child ID does not inherently make nested routes invalid; ownership consistency and authorisation still need checking.
- Query parameters narrow/order/page collections. Example: status=open, sort=-created_at, limit=20. Minus sign for descending is an API convention, not universal HTTP syntax.
- Non-CRUD actions can be explicit action endpoints or resource creation. Updating a documented status through PATCH can also be valid when intentional and validated; avoid hidden side effects.
- Sequential IDs can aid enumeration and expose volume clues. UUIDs reduce guessability but do not replace authorisation or eliminate data-access risks.
- /v1 is one versioning strategy, not an HTTP requirement; breaking changes require deliberate compatibility planning regardless.

### Current explanation

2026-12-20: On request, supplied buildPath solution using Object.entries, explicit exclusion of undefined/null/empty string, encodeURIComponent on key and value, ordered array joined with &, and conditional ? suffix. Preserves 0/false. Assumes base is a plain path as exercise examples imply; pre-existing queries/fragments unspecified. Explained steps; dashboard tests not confirmed.

User supplied buildPath(base, filters) browser exercise. Explain before solution: turn filter entries into ordered query key/value pairs, omit only undefined/null/empty string, preserve 0 and false, return unchanged base if no entries remain. Query starts with ? and pairs separated by &; encode keys/values so reserved characters remain data. Example /orders with status=open, limit=20, search="" produces /orders?status=open&limit=20. No solution or tests yet; behaviour for a base already containing a query/fragment not specified by screenshot.

Start with resource = thing the API exposes, path = which thing, method = requested action. Reuse user/order examples without application code. Learner understanding not yet confirmed.

## 2026-12-20 — HTTP: the vocabulary you are judged on

Status: lesson supplied; beginning conceptual discussion, no code or exercises assigned.

### Lesson topics

- Methods: GET reads, POST creates/triggers, PUT replaces a resource's representation, PATCH partially updates, DELETE removes.
- Safe methods request no application-state change; incidental logging/metrics can still occur. GET, HEAD, OPTIONS and TRACE have safe semantics under HTTP, so the lesson's "only GET and HEAD" is a simplification.
- Idempotency concerns intended server effect of repeated identical requests, not identical response codes/bodies. PUT and DELETE are idempotent; GET/HEAD/OPTIONS/TRACE also have idempotent semantics. POST/PATCH are not inherently idempotent but can be designed for retry safety.
- Status families and common codes: 200, 201, 204, 400, 401, 403, 404, 409, 422, 429, 500, 503.
- Status numbers allow automated clients to react; messages help humans understand details. A code is a signal, not a guarantee of how every client retries.
- 401: missing/invalid authentication; 403: request refused, commonly insufficient permission despite valid identity. Deliberate 404 can avoid disclosing a private resource's existence.
- 5xx means a server-side failure, not necessarily a developer mistake; temporary dependencies can fail. Retry safety still matters.
- The short-link assignment explicitly requires malformed URLs to return 400, regardless of general 400/422 design options.

### Current discussion

2026-12-20: Learner submitted isRetryable using six equality comparisons joined by ||, returning true on a match and false otherwise. Logic matches exercise for numeric inputs. Suggested === instead of == to avoid coercion (e.g. string "408" matching number 408). Explained || as OR and fallback false. Reviewed by inspection; browser tests not confirmed.

2026-12-20: Supplied isRetryable(status) exercise. Required exercise policy: true for numeric 408, 429, 500, 502, 503, 504; false for everything else. Starter always returns true and ignores status. Explain numeric input versus prior result object, boolean output, temporary-failure rationale and default false before giving solution. No solution or test execution yet. Real-world retry policy also depends on operation retry safety, delay/Retry-After and bounded attempts; status alone is not blanket permission to retry a write.

User supplied statusFor attempt: recognised status mappings correct, but compares whole result object with strings rather than result.kind. Only returns fallback 500 for explicit unavailable; unknown kinds fall through to undefined. Feedback: compare result.kind using strict equality, preserve recognised mappings, use unconditional final return 500 for every unrecognised kind. Exercise does not list unavailable as a recognised kind, so it falls back to 500 even though actual temporary service unavailability commonly uses 503. User browser tests not yet confirmed. Provide focused correction rather than replace entire attempt.

Starting with why a response includes a machine-readable status code and a human-readable explanation. Learner understanding not yet confirmed. Work through methods, safety/idempotency and individual codes progressively; preserve reading-first preference.

## 2026-12-17 — How this program works

Status: lesson supplied and discussed; learner understanding not yet checked.

### Concepts discussed

- Certificate depends on assessed work, rather than attendance or reading alone.
- Points cannot compensate for a missing mandatory milestone.
- Automated checks observe behaviour (availability, malformed-input responses); humans assess design decisions.
- Lessons include unrecorded questions and browser coding exercises intended for practice.
- Backend failure cases include duplicate operations and cross-user data access, which may be less visible than interface bugs.
- Aim for at least 70% on assessment because supplied threshold descriptions conflict.

### Learner reflections

- What I understood: awaiting learner response.
- What confused me: awaiting learner response.
- What I can demonstrate: awaiting exercise evidence.

### Understanding questions — awaiting answers

1. You earn 80/100 but have not completed community contributions. Can you receive the certificate? Why?
2. Your service works with valid input but returns 500 when a URL is malformed. What does that reveal about your implementation?
3. Why might an automated check pass a service while a human reviewer still finds problems?

### Exercises and feedback

2026-12-18: On explicit request, provided makeCounter solution: declare `let count = 0` inside the outer makeCounter function, before returning the incrementing function. Each outer call creates separate state; the returned function retains access to that state (a closure). Keep count outside the inner function so it is not reset on each increment. Solution explained; browser test execution and learner understanding not yet confirmed.

2026-12-18: User supplied browser JavaScript makeCounter exercise and requested problem explanation first. Current count is declared outside makeCounter; returned functions share it. Expected: independent counters retain their own sequence (A: 1, 2; B first call: 1; A next: 3). Current sequential example yields A: 1, 2; B: 3; A: 4. Explain factory versus returned counter, shared state and expected behaviour without revealing fix. This bug occurs even without concurrency. No edits to exercise, tests or solution attempted. Browser exercise uses JavaScript; selected project stack remains Java/Spring Boot.

No coding exercises attempted or reviewed yet. Record attempts, observations, hints used, corrections and what the learner can now explain as they occur.

## 2026-12-17 — What a backend actually is

Learning preference update: user requested reading and understanding first, before code. Defer the suggested exercises and code examples until the learner is ready; focus on plain-language conceptual discussion.

Status: lesson supplied; explanation and reasoning exercise assigned. No learner answers or running exercise evidence yet.

### Concepts

- 2026-12-18: "Where the boundary sits" explained as the trust boundary where externally supplied requests enter backend handling. Frontend validation improves usability but can be bypassed; backend must validate inputs before using/storing them and verify identity/permissions for protected operations. Short-link example: reject a missing/malformed target URL with a field-specific 400 before storage. Valid input is not automatically authorised input. No code introduced; understanding not yet checked.

- 2026-12-18: Follow-up on "stateless": HTTP does not automatically connect requests into a remembered conversation. Login does not automatically identify later requests; the browser typically sends a session cookie/token again. Server-side session storage and database persistence are compatible with stateless HTTP. Avoid saying the server forgets all data or that every request must contain all stored application data.

- 2026-12-18: Request/response shape explained without code using viewing a short link's visit count. Request: method (action), path (resource), headers (metadata/context), optional body (submitted data). Response: status (outcome), headers (metadata), optional body (returned data). Bodies are not always present. HTTP statelessness means requests do not inherently establish remembered identity; cookies/tokens can associate requests with an account/session, while the backend can still store data. Explanation delivered; understanding not yet confirmed.

- "It has no user" clarified: the backend serves users, but normally has no interactive operator sitting at its terminal to answer prompts when a request fails. It needs predefined failure behaviour: respond with a useful error, log for investigation, or retry only where appropriate. Example: database unavailable; return a temporary-failure response rather than wait for a person to intervene. Explanation delivered without code; learner understanding not yet confirmed.

- A typical HTTP backend is a long-running process listening on a port. A port identifies a network endpoint; 8080 is a common local server port.
- Requests contain a method, path, headers and optionally a body. Responses contain a status, headers and optionally a body. Not every request has a body.
- Process-wide/shared state can survive between requests within that process. Request-local variables are different: they are not automatically shared across users.
- In Java, static fields and mutable fields of shared Spring components can introduce cross-request state. Never store a user's request identity in a shared currentUser field.
- Requests may overlap; concurrent read-modify-write operations can lose updates. Example: two requests read count 10, each writes 11, losing one visit. A database-side atomic increment is a candidate solution, to be learned later.
- HTTP statelessness does not mean the backend has no stored data. Identity can be carried by a session cookie/token and checked server-side; persistent data can live in a database.
- Validate all client input on the server, even when a frontend already validates it. Callers can bypass the frontend.
- Services need deliberate failure handling and logging without an interactive operator. Retrying writes blindly can duplicate effects.

### Precision notes

- The lesson's opening is a useful HTTP-service model, not an exhaustive definition: backend workers need not listen for HTTP.
- "A variable is still there" applies to state that outlives the request, not all local variables.
- A browser reload can also retain cookies/local storage; HTTP statelessness concerns request semantics, not an absence of persistence everywhere.

### Reasoning exercise — awaiting learner answers

1. A shared currentUser field is set to Asha by request A, then to Ravi by request B before A finishes. Whose name might A return, and why is that dangerous?
2. A link has 10 visits. Two requests both read 10 and each saves 11. What should the total be, what is stored, and what went wrong?
3. The frontend checks URLs. Why must POST /links validate the URL again?

### Learner reflections and feedback

- Concurrent requests explained conceptually using a restaurant: one order can wait for cooking while another is accepted. Requests overlap in progress; they need not execute at exactly the same instant. Shared resources require coordination, illustrated by two people trying to borrow the last available book. No code or exercise assigned; understanding not yet confirmed.

- What I understood: awaiting learner response.
- What confused me: awaiting learner response.
- What I can demonstrate: awaiting exercise evidence.
- Dashboard end-of-lesson questions/browser exercises: not yet supplied.
