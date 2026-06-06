# Security Policy

## ⚠️ This repository is intentionally vulnerable

**Oregon Civic Insights is a demonstration repository.** Every vulnerability in it is deliberate. The dependency versions are pinned to known-vulnerable releases so that **IBM Concert** can detect, correlate, and visualize the corresponding CVEs during a product demonstration.

## No disclosures needed

Do **not** open security advisories, CVE reports, or vulnerability disclosures against this repository. The vulnerabilities are known, documented (see `README.md`), and present on purpose. There is nothing here to fix.

## Scope and safety

- This code is for **demo and lab use only**.
- It must **not** be deployed to production or any environment touching real users or real data.
- The services use only mock data. They perform no destructive actions and are safe to run locally.
- **No live exploit payloads** (e.g. JNDI lookup strings) are embedded in this repository. The repo carries vulnerable dependency *versions* and the code paths that reach them — that is what an SCA scanner like Concert detects. If you need to demonstrate active exploitation, do so only in an isolated private lab.

## No real secrets

No credentials, tokens, or secrets are committed. Deployment configuration uses placeholders (`<YOUR_GITHUB_TOKEN>`, `quay.io/REPLACE_ME/...`, `${{ secrets.QUAY_USERNAME }}`) that you fill in your own environment.

## Bundled vulnerable libraries

The third-party libraries pinned here retain their original upstream licenses. They are included unmodified at vulnerable versions solely for detection-demo purposes.
