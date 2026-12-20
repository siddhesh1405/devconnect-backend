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

## Verification status

Local API integration suite has been run against real embedded PostgreSQL. A live API URL will only be added after a deployment is reachable and checked. No deployment account or paid resource is assumed.

## Account verification

Render may require payment/account verification even when both resources use the free plan. The initial plan returned `need_payment_info`; no resources were deployed. Complete the provider's account verification in its dashboard, then retry planning. Do not send card details through chat.
