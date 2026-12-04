# GitHub integration

## Feature and bugfix changes

Inspect the working tree before branching and keep pre-existing edits out of the story diff. Create the branch from `develop` using `feat/WTH-<ticket-number>-<short-description>` for a feature or `fix/WTH-<ticket-number>-<short-description>` for a bugfix. Start the commit message and PR title with the Jira key, as required by [AGENTS.md](../../AGENTS.md).

Review the complete story diff against `develop` and set the PR base explicitly to `develop`. Stop and resolve any conflicting base before PR creation. Use the [WeatherToday PR template](../../.github/pull_request_template.md) with the Jira link, acceptance evidence, verification results, and screenshots for relevant UI changes. Push the branch and open the PR only when authorized.

## Release promotion

Cut `release/<version>` from `develop` and open the release PR into `main`. Only release PRs target `main`. Follow the human approval requirement and avoid direct pushes to `main`.

## CI evidence

[Android CI](../../.github/workflows/android-ci.yml) runs for PRs targeting `develop` and pushes to `develop`, `feat/**`, `fix/**`, or legacy `feature/**` branches. Manual dispatch remains available. Check the results for the actual review commit before claiming hosted verification.
