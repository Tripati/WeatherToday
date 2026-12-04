# Execute a Jira story in WeatherToday

Use Jira for requirements and acceptance criteria, GitHub for review and evidence, and local notes to carry decisions between stages. This workflow adapts the STAR Android sequence to the commands and checks already used in WeatherToday.

## Setup

Open the WeatherToday checkout in Codex. Read [AGENTS.md](../AGENTS.md), connect Atlassian for Jira and GitHub for the repository, and prepare the JDK and Android SDK described in the [README](../README.md).

The [command packages](../workflow/README.md#command-entry-points) are distributed at user or team scope. With the Codex skill installed, invoke a stage as `$weathertoday-jira start-story WTH-16`. With the Cursor plugin installed, select `/start-story` and pass `WTH-16`. Each stage also works by asking the assistant to follow its repository prompt. For example:

> Read AGENTS.md and workflow/teams/android/commands/start-story.md. Start WTH-16 and report any missing acceptance criteria.

Keep the issue's working files under `~/.weathertoday-workflow/stories/WTH-16/`. The shared prompts and templates live in [workflow/](../workflow/README.md). Jira issue notes, approvals, and test evidence should be shared in the appropriate Jira or GitHub record when authorized.

[Open the animated workflow walkthrough](jira-workflow-walkthrough.html).

## Branch and release policy

Create feature branches as `feat/WTH-<ticket-number>-<short-description>` and bugfix branches as `fix/WTH-<ticket-number>-<short-description>`. Branch from `develop`, open the PR into `develop`, and start commit messages and PR titles with the Jira key. For a release, cut `release/<version>` from `develop` and open a release PR into `main`. Only release PRs target `main`. Human approval is required before merging.

Android CI runs for PRs targeting `develop` and pushes to `develop`, `feat/**`, `fix/**`, or legacy `feature/**` branches. Manual dispatch remains available.

## From Jira issue to pull request

Run one command at a time in Codex chat. Replace `WTH-16` with your Jira issue key.

| Stage | Codex command | Developer action | Output |
| --- | --- | --- | --- |
| [Setup](../workflow/teams/android/commands/setup.md) | `$weathertoday-jira setup` | Confirm repository access, Jira access, and local tools. | Ready environment or a specific blocker |
| [My work](../workflow/teams/android/commands/my-work.md) | `$weathertoday-jira my-work` | Find an assigned issue if you do not have its key. | Jira keys and statuses |
| [Start story](../workflow/teams/android/commands/start-story.md) | `$weathertoday-jira start-story WTH-16` | Import the Jira issue and check the acceptance criteria. | Local story and stage records |
| [Research](../workflow/teams/android/commands/research.md) | `$weathertoday-jira research WTH-16` | Review the production code path, relevant [BRD](BRD.md) and [HLD](HLD.md), existing tests, and linked designs. Resolve scope questions. | Research notes |
| [Plan](../workflow/teams/android/commands/plan.md) | `$weathertoday-jira plan WTH-16` | Review the proposed change and acceptance checks. Explicitly approve the scope before implementation. | Approved spec |
| [Implement](../workflow/teams/android/commands/implement.md) | `$weathertoday-jira implement WTH-16` | Work on an isolated Jira-keyed branch and verify the approved change. | Code, tests, and implementation notes |
| [Local PR review](../workflow/teams/android/commands/local-pr-review.md) | `$weathertoday-jira local-pr-review WTH-16` | Review the full story diff against `develop`. Resolve blocking findings. | Reviewed diff and verified criteria |
| [Create PR](../workflow/teams/android/commands/create-pr.md) | `$weathertoday-jira create-pr WTH-16` | Authorize the push and PR creation. Confirm any proposed Jira write. | GitHub PR link, test evidence, and Jira review handoff |

Run focused tests for the affected modules first. Before pushing a code change, run the project checks below. Run instrumentation on an emulator or device when the critical journey or persistence behavior changes. Record a skipped or failed check explicitly.

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
./gradlew connectedDebugAndroidTest
```

Open the PR with the existing template. Include the Jira key, acceptance evidence, checks run against the review revision, and any known gaps. After human review and merge, verify the team's acceptance criteria and link the evidence before closing the Jira issue.

## Worked example — WTH-16 optional geocoding metadata

[WTH-16](https://weathertoday.atlassian.net/browse/WTH-16) is a small contract change. An Open-Meteo geocoding result should decode even when the optional country and region fields are omitted.

1. Import the issue and trace the geocoding DTO and its MockWebServer test.
2. In the spec, expect omitted metadata to decode as null, supplied metadata to survive decoding, and an empty geocoding response to remain empty.
3. Verify the actual source before making a change. The current checkout contains defaults in the [geocoding DTO](../core/network/src/main/java/com/weathertoday/app/data/remote/dto/GeocodingResponseDto.kt) and a [contract test](../core/network/src/test/java/com/weathertoday/app/data/remote/OpenMeteoContractTest.kt). If the requirement is already satisfied, record evidence for the existing change and verify any remaining Jira acceptance criteria.
4. For a baseline that still has the defect, use `fix/WTH-16-geocoding-optional-metadata` after approval. Focus verification with `./gradlew :core:network:testDebugUnitTest`, then run the project checks relevant to the change. Use the Jira key in the PR title and link the contract test as acceptance evidence.
