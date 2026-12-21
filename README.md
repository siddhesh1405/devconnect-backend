# Short Link Service

A Java 17 / Spring Boot 4.2 HTTP API backed by PostgreSQL. Create a short link, follow it, and inspect its visit count.

**Live API:** https://siddhesh-short-links-tfy7.onrender.com

**Health:** [https://siddhesh-short-links-tfy7.onrender.com/health](https://siddhesh-short-links-tfy7.onrender.com/health)

Verified publicly on 21 December 2026: create/repeat, redirect, counts, malformed input and unknown codes.

- [Setup, API reference and design decisions](short-link-service/README.md)
- [Deployment instructions](DEPLOYMENT.md)

```text
POST /api/v1/links              Create or reuse a short link
GET  /r/{code}                  Count a visit and redirect
GET  /api/v1/links/{code}/stats  Read visit statistics
GET  /health                    Process health
```

[Deploy to Render](https://render.com/deploy?repo=https://github.com/siddhesh1405/devconnect-backend)

The repository includes a free-plan Render web service and PostgreSQL blueprint. Review the provider's plan limits before deployment; free databases expire after 30 days. The current free database expires on 20 January 2027; renew or replace hosting before then if continued availability is required.
