# Program Requirements

Recorded from user-provided DevConnect backend dashboard and first lesson on 2026-12-17. These are reference notes, not confirmation of completed work.

## Completion and scoring

- All seven mandatory milestones must be completed.
- At least 70/100 overall.
- Minimum three-day enrolment period before certificate issuance, even if work is finished earlier.
- Knowledge threshold is inconsistent: summary and first lesson say 60%, fundamentals milestone says 70%. Aim for at least 70%; discrepancy remains unresolved.
- Assessment: 25 questions from a bank (first lesson says 40), 45 minutes, three attempts, best attempt counts.
- Lessons and practice exercises are unassessed and do not appear on the certificate.
- Enrolled requirement version stays applicable until completion, according to supplied page.
- Certificate records checked competencies/program completion; it is not employment or an accredited qualification, per public program scope reviewed earlier.

| Area | Points |
| --- | ---: |
| Knowledge | 15 |
| Two practical tasks | 30 |
| Final project | 30 |
| Community | 10 |
| Documentation | 5 |
| Professional practice | 10 |

## 1. Backend fundamentals

Complete the lessons and assessment. Dashboard plan reorders around missed topics after assessment.

## 2. Short-link service — assigned brief B

- Running HTTP service, at least three endpoints: create, follow and count visits.
- Malformed target URLs return 400 naming the field before storage, never an input-triggered 500.
- Unknown short code returns 404.
- Choose 301 or 302 deliberately and justify in README.
- Repeating the same create request/URL must not silently create two codes; return the same result.
- Build in a repository of your own; submit link for review.

## 3. Library loans — assigned brief A

- Model books, copies, members and loans with at least three related tables and foreign keys.
- Seed at least 10,000 loans.
- Endpoint: a member's currently borrowed books, newest loan first, including title and due date.
- List endpoint under 200 ms on seeded data; document measurement conditions honestly.
- README includes query plans before and after added index.
- Prevent a copy being lent twice using a database constraint or transaction, not application checks alone. Explain choice.
- Submit repository link for review.

## 4. Final project — assigned brief A

- Deployed, reachable public service, linked repository and README.
- Accounts and authentication; protected request without credentials returns 401.
- Users cannot read or write other users' rows; demonstrate with a test.
- One meaningful write operation is retry-safe; repeated identical request returns first result without duplicate row. Explain repeat recognition.
- Actionable errors identify what was wrong.
- No committed secrets.
- Project domain not chosen yet.

## 5. Community contribution

- Five substantive contributions to five different other members, written after enrolment.
- Under other members' posts in the feed or communities: code review, specific feedback or answers.
- Dashboard says at least two sentences / a few sentences; write substantive explanations, not filler.
- Multiple replies to one person count once.
- Press "Count my contributions" / check button to update qualified count.
- Introduction alone is not established as qualifying.
- Do not claim to have tested or inspected work without doing so.

## 6. Documentation — final-project README

- Stranger can clone, run and call one endpoint within 20 minutes using README alone.
- Concrete prerequisite versions.
- Every environment variable: source, requirement and whether service starts without it. Document names and instructions, never secret values.
- Every endpoint: path, inputs, outputs, success and failure status codes.
- Explain data model and decisions to revisit at ten times traffic.
- Known limitations and broken behaviour disclosed.
- Submit for review.

## 7. Professional practice

- Connect a repository once; subsequent merged PRs are automatically counted.
- Three merged PRs, each describing what changed and why.
- Supplied wording does not require external open source or an independent reviewer; do not invent those requirements.
- Whether contributions overlap with PR credit is not established.

## Lesson order

1. How this program works (7 min)
2. What a backend actually is (16)
3. HTTP: the vocabulary you are judged on (20)
4. Designing resources and URLs (16)
5. Before the baseline assessment (8)
6. Reviewing somebody else's backend (12)
7. Validation at the boundary (20)
8. Errors: what to return, what to log, what to hide (18)
9. Idempotency: the request that arrives twice (20)
10. Authentication: proving who is calling (20)
11. Authorisation: deciding what they may do (18)
12. Passwords, hashing and what to do when the database leaks (20)
13. Rate limiting and abuse (18)
14. Data modelling: getting the shape right first (22)
15. SQL that holds up (20)
16. Indexes and the N+1 problem (20)
17. Transactions: all of it or none of it (20)
18. Concurrency: the bug that needs two users (20)
19. Pagination that survives new rows (18)
20. Caching: what, where, and for how long (18)
21. Background jobs and queues (18)
22. Knowing what your service is doing (18)
23. Testing a backend (20)
24. Deployment, configuration and secrets (18)
25. Changing the schema while it is running (18)
26. Documentation somebody can actually use (16)
27. The final project (12)
