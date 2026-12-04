# WeatherToday Jira workflow

This package adapts the STAR Android story lifecycle to WeatherToday. It contains reusable Codex prompts and templates. See the [developer guide](../docs/JIRA_DEVELOPER_WORKFLOW.md) for setup, commands, and a worked example.

- [Shared templates](shared/templates/) define the local story, research, spec, stage, and verification records.
- [Jira integration](integrations/jira.md) defines issue lookup and tracker updates.
- [GitHub integration](integrations/github.md) defines the branch, review, and evidence handoff.
- [Android commands](teams/android/commands/) contain one prompt per stage.

Use the repository's [engineering instructions](../AGENTS.md) throughout. Commit this package as team tooling. Store each issue's working notes outside the repository under `~/.weathertoday-workflow/stories/<JIRA-KEY>/`. Keep tokens and private configuration in the connected service or the user's credential store.

## Command entry points

- **Codex:** Install the [WeatherToday Jira skill](distribution/codex/weathertoday-jira/SKILL.md) at user or team scope. In a WeatherToday chat, invoke it with `$weathertoday-jira start-story WTH-16`. Change the stage and issue key as needed.
- **Cursor:** Distribute [the Cursor plugin package](distribution/cursor/) through the team marketplace or install it at user scope. Select its `/start-story` command and provide the Jira key. Use the plugin-qualified command if a second plugin supplies the same alias.
- **Direct prompt:** Open the checkout and ask your assistant to follow the desired file under `workflow/teams/android/commands/`.

The bundles dispatch to the prompts in the checkout. Jira and GitHub connectors must be available in the client performing the stage.
