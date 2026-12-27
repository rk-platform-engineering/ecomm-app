# ecomm-app

A small ordering service to practise running a real application on minikube:
Spring Boot REST API, PostgreSQL and Redis cache. Simulated customers can be switched on with
`traffic.enabled` in `values.yaml`.

## The use case: a customer places an order

1. `GET /api/products/{id}` reads the product from Redis, or from PostgreSQL on a miss.
2. `POST /api/orders` takes stock and saves the order in one transaction.
3. After the commit, the cached product is removed so the next read shows the new stock.

The web page at `/` shows the products and the latest orders, and lets you order.

Also: `GET /api/products`, `GET /api/orders` (latest 10). If Redis is down, the app keeps working
from the database and logs a warning.

## Deploy to minikube

1. Create the GitHub repository `rk-platform-engineering/ecomm-app` and push this folder to it.
2. In the repository, add the Actions secrets `DOCKERHUB_USERNAME` (`karavadir`) and
   `DOCKERHUB_TOKEN` (Read & Write).
3. Wait for the build to pass. It commits the image tag.
4. Register it with Argo CD, once: `kubectl apply -f argocd/application.yaml`

After that, every push to `main` is built and deployed automatically.

## Deploy from GitHub (self-hosted runner)

`.github/workflows/deploy.yml` deploys after each successful build, or by hand from
**Actions → Deploy to minikube → Run workflow**. It replaces step 4 above.

One-time setup on your laptop: **Settings → Actions → Runners → New self-hosted runner → Windows**,
run the commands GitHub shows, add the label `minikube`, then start it with `run.cmd`. Keep that
window open. Do not install it as a service: the service account has no access to your kubectl.

Security: a runner executes repository code on your laptop. On a public repository, set
**Settings → Actions → General → Require approval for all external contributors** first.

## Watch it

```bash
kubectl -n ecomm get pods
kubectl -n ecomm logs deploy/customers -f
kubectl -n ecomm logs deploy/ecomm-app -f
kubectl -n ecomm port-forward svc/ecomm-app 8082:80   # then open http://localhost:8082/api/orders
```

## Failure lab

**Actions → Failure lab → Run workflow**

| Scenario | What you should find |
|---|---|
| `wrong-image` | New pod in `ImagePullBackOff`; old pods keep serving |
| `wrong-db-password` | New pod in `CrashLoopBackOff`; the log says password authentication failed |
| `cache-down` | No crash. The app logs "cache unavailable" and reads the database |
| `restore` | Back to healthy |

## Run the tests

`./gradlew test` (no database or Redis needed).
