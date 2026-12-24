# Security policy

This is a learning repository: example tests and a local practice site, not a deployed application.

## Reporting a problem

If you find a security problem, such as a committed secret or a dependency with a known vulnerability,
open a GitHub issue **without** the secret itself, or use GitHub's private vulnerability reporting for this
repository if it is turned on.

## What the repository does to stay safe

- Dependabot proposes Maven and GitHub Actions updates every week.
- No passwords or keys are in the code; the Grid address comes from `SELENIUM_REMOTE_URL`.
- The practice site listens only on the loopback address and serves only `src/test/resources/site`.
- The only login in the code is the made-up practice login for the local site.
- CI workflows only have read access to the repository.

## Notes for learners

- Put cloud Grid keys in CI secrets, never in a URL that is committed or printed in logs.
- Screenshots and reports can contain whatever the page showed; do not publish them from real systems.
