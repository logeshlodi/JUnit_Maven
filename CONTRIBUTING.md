# Contributing

Thank you for helping improve this learning repository. Every example is a test that runs and teaches one idea.

## Ground rules

- **Put a test in the package for its topic** (`t01_basics` … `t19_junit4_migration`), and explain the idea
  in its Javadoc: what it shows and why.
- **One idea per test class.** Keep examples small; do not add a framework to show a single annotation.
- **Tests must pass.** An example that fails on purpose belongs in a comment or a `@Disabled` test with a reason.
- **No `Thread.sleep` to wait for a page.** Use an explicit wait in a page object.
- **No public demo sites in the default build.** Add a page to `src/test/resources/site` instead.
- **No secrets.** Read keys and URLs from system properties or environment variables.

## Before you open a pull request

1. `./mvnw verify` passes (use `-Pno-browser` if you have no browser; CI runs the browser tests).
2. No new compiler warnings (`-Xlint:all` is on).
3. New topics are listed in README and `docs/LEARNING-ROADMAP.md`, with interview questions in `docs/INTERVIEW-PREP.md`.
4. `CHANGELOG.md` mentions anything a learner would notice.

## Commit messages

Say what changed and why, in the present tense: "Wait for the message instead of sleeping".
