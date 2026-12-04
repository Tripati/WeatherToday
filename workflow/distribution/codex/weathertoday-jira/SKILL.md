---
name: weathertoday-jira
description: Run one WeatherToday Android Jira workflow stage, from issue intake and planning through implementation, review, and PR handoff.
---

Use from a WeatherToday checkout containing `workflow/teams/android/commands/`. Read `AGENTS.md` and [the workflow guide](workflow/README.md) from that checkout.

Accept one stage and, for story-specific stages, one full Jira key. Example: `$weathertoday-jira start-story WTH-16`.

Supported stages are `setup`, `my-work`, `start-story`, `research`, `plan`, `implement`, `local-pr-review`, and `create-pr`. Read `workflow/teams/android/commands/<stage>.md` for the selected stage. If the stage or required Jira key is missing, ask for it. Run the selected stage, report its outcome, and identify the next gate.

Check recorded scope approval before product changes. A stage invocation does not itself authorize a push, PR creation, Jira transition, or Jira comment. Follow the authorization and evidence requirements in the selected prompt.
