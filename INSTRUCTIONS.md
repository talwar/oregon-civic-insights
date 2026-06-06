# INSTRUCTIONS — Oregon Civic Insights

Read this after extracting the archive. It walks you from an empty folder to CVEs lighting up in IBM Concert's Arena View.

> ⚠️ This repo is **intentionally vulnerable**. Push it only to a repo you control, clearly labeled as a demo. Never deploy to production.

---

## 0. Prerequisites

- `git`, `docker` (or `podman`), and `oc` (OpenShift CLI) installed
- A GitHub account and a Personal Access Token (`<YOUR_GITHUB_TOKEN>`)
- A Quay.io account (`<QUAY_USERNAME>`, `<QUAY_TOKEN>`)
- Access to your OpenShift cluster and to IBM Concert with the GitHub, container-registry, and Instana connectors available

---

## 1. Create the GitHub repo

On GitHub: create a new **public** repo named `oregon-civic-insights` (no README/license — this repo already has them).

Then, from the extracted folder:

```bash
cd oregon-civic-insights
git init
git add .
git commit -m "Initial commit — Oregon Civic Insights (intentionally vulnerable demo)"
git branch -M main
git remote add origin https://github.com/<YOUR_GITHUB_USER>/oregon-civic-insights.git
```

## 2. Push the code

```bash
# Use your PAT when prompted for a password, or embed it once:
git push -u origin main
```

If pushing over HTTPS with a token:
```bash
git remote set-url origin https://<YOUR_GITHUB_USER>:<YOUR_GITHUB_TOKEN>@github.com/<YOUR_GITHUB_USER>/oregon-civic-insights.git
git push -u origin main
```

## 3. Build the container images

Locally (fastest for the demo):

```bash
docker build -t quay.io/<QUAY_USERNAME>/civic-insights-java:0.1.0   services/java-records-api
docker build -t quay.io/<QUAY_USERNAME>/civic-insights-python:0.1.0 services/python-insights-api
docker build -t quay.io/<QUAY_USERNAME>/civic-insights-node:0.1.0   services/node-reporting-service
```

Also tag `:latest` if you want both tags scanned:
```bash
docker tag quay.io/<QUAY_USERNAME>/civic-insights-java:0.1.0   quay.io/<QUAY_USERNAME>/civic-insights-java:latest
docker tag quay.io/<QUAY_USERNAME>/civic-insights-python:0.1.0 quay.io/<QUAY_USERNAME>/civic-insights-python:latest
docker tag quay.io/<QUAY_USERNAME>/civic-insights-node:0.1.0   quay.io/<QUAY_USERNAME>/civic-insights-node:latest
```

> The GitHub Actions workflow (`.github/workflows/build.yml`) will also build on push, and will push to Quay.io automatically if you set `QUAY_USERNAME` and `QUAY_TOKEN` as repo secrets. Update `IMAGE_NAMESPACE` in that file from `quay.io/REPLACE_ME` to your namespace.

## 4. Push images to Quay.io

```bash
docker login quay.io -u <QUAY_USERNAME> -p <QUAY_TOKEN>
docker push quay.io/<QUAY_USERNAME>/civic-insights-java:0.1.0
docker push quay.io/<QUAY_USERNAME>/civic-insights-python:0.1.0
docker push quay.io/<QUAY_USERNAME>/civic-insights-node:0.1.0
# plus the :latest tags if you created them
```

Make the Quay repos **public** so Concert's registry connector can read them without extra auth (or configure the connector with pull credentials).

## 5. Deploy to OpenShift

Edit the image references in `kubernetes/10-`, `20-`, `30-*.yaml` — replace `quay.io/REPLACE_ME/...` with `quay.io/<QUAY_USERNAME>/...`. Then:

```bash
oc login <your-cluster>
cd kubernetes
chmod +x 99-deploy.sh
./99-deploy.sh

# verify
oc get pods -n civic-insights
oc get routes -n civic-insights
```

Hitting each Route's `/health` (and the `/api/...` endpoints) generates runtime activity so Instana sees live workloads.

## 6. Configure Concert's GitHub connector

In IBM Concert → Connectors → GitHub:
- Authorize Concert against your GitHub account/org
- Add `oregon-civic-insights` as a scanned repository
- Concert reads the dependency manifests (`pom.xml`, `requirements.txt`, `package.json`) and resolves CVEs from the pinned versions

## 7. Configure Concert's container registry connector

In IBM Concert → Connectors → Container Registry (Quay.io):
- Point it at `quay.io/<QUAY_USERNAME>`
- Add the three `civic-insights-*` image repos (or let it discover them)
- Concert scans the image manifests/layers for the same (and any additional base-image) CVEs

Optionally configure the **Instana** connector against the `civic-insights` namespace so runtime correlation populates.

## 8. How long to wait for the first scan

- GitHub source scan: typically **5–15 minutes** after the connector is added
- Registry image scan: **10–30 minutes** depending on image size and queue
- Instana runtime correlation: appears once telemetry has flowed for a few minutes after deploy

Give it **~30 minutes** end-to-end before the demo for everything to correlate. Trigger a manual rescan in Concert if available rather than waiting.

## 9. What you should see in Concert's Arena View

- **Total CVEs ~15+** across the three services (5 Critical, 6 High, 4 Medium from this repo; base images may add more)
- **Critical count ≈ 5**: Log4Shell (CVE-2021-44228) + Spring4Shell (CVE-2022-22965) + urllib3 (CVE-2023-43804) + pyyaml (CVE-2020-1747) + requests (CVE-2018-18074) + lodash (CVE-2021-23337)
- **Risk topology graph** with three new nodes — `java-records-api`, `python-insights-api`, `node-reporting-service` — colored by severity
- **Top-vulnerabilities table**: service / CVE / library / fix-available, with Log4Shell at the top
- Where Instana is wired, the Java service should show as **runtime-reachable** (the controller logs user input via log4j), distinguishing "present" from "exploitable"

### Demo tip
Open with the Java service and Log4Shell — it's the most recognizable CVE. Then show the cross-language correlation (Python + Node) to make the point that Concert governs the whole stack, not one ecosystem.

---

## Wiring into the demo UI

Your existing `oregon-citizen-services.html` page has 7 layers; these three services feed **Layer 3 — Risk View**, which fetches Concert's REST API and renders the CVE counts, topology, and table described above.
