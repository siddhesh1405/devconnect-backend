# Deploy the live API

## Render blueprint

1. Open [Deploy to Render](https://render.com/deploy?repo=https://github.com/siddhesh1405/devconnect-backend) and sign in with GitHub.
2. Authorise access to this repository if requested.
3. Review the blueprint: one Docker web service and one PostgreSQL database, both explicitly set to **free**, in Frankfurt. Do not select paid upgrades unless you want them.
4. Deploy the blueprint. Database connection values are injected by Render; no secrets need committing.
5. Wait for the Docker build and web service health check to succeed. Copy the actual web-service URL from Render.
6. Open `/health`, then repeat the README create/follow/stats requests using the live URL in place of `http://localhost:8080`.
7. Check malformed URLs produce 400, an unknown code produces 404, and creating the exact same URL twice produces the same code. Restart the web service and verify the link and count still exist.

The Dockerfile and Render configuration are prepared in this repository. A successful local test does not establish that a deployment is live; use the actual provider deployment status and public HTTP checks.

## Free-plan limits

Render free web services sleep after 15 minutes without traffic and can take around a minute to wake. Free PostgreSQL expires after 30 days and has no backups. Keep the service alive through the intended review window and plan how to replace/upgrade the database before expiry if needed. Review current [free-plan limits](https://render.com/docs/free) before provisioning. Reviewers should be told about possible cold starts.

## Manual Docker alternative

Use `short-link-service` as the Docker build context and its Dockerfile. Configure the variables listed in the API README. Use a PostgreSQL service with persistent storage; do not store the database in an ephemeral Java container. Set DATABASE_URL as a JDBC URL if your provider gives only a postgres:// connection string, and supply username/password separately. Provider SSL settings may also be required.

## Verified live deployment

Live API: https://siddhesh-short-links-tfy7.onrender.com

Verified on 21 December 2026 against source commit `4dfa67b`: health 200; creation 201; repeated create returns the same body/code; initial count 0; redirect 302 with correct Location and no-store; count becomes 1; malformed JSON/missing/invalid/wrong-type URL returns field-specific 400; unknown follow/stats codes return 404. Local and GitHub integration tests also cover concurrent creates and counters.

Render deployment: `dep-dckp8ld6e07s73d089og`, status live. Free PostgreSQL expires **20 January 2027 at 21:03 UTC**. The API may cold-start after inactivity. No account credentials are stored in this repository.

## Account verification

If a future Render plan reports `need_payment_info`, inspect the provider account requirements. The current deployment succeeded in a different confirmed workspace using free resources.
