# Jira integration

Use the connected Atlassian tools. Discover the accessible Jira sites and select the site hosting the WeatherToday project. Use the Jira project key from the issue, with `WTH` as the default when searching WeatherToday work.

To find assigned, unfinished issues, start with:

```jql
project = WTH AND assignee = currentUser() AND statusCategory != Done ORDER BY updated DESC
```

Fetch a story by its full key. Capture its issue URL, type, summary, description, acceptance criteria, linked work, and relevant design or requirement links. Preserve the issue's acceptance wording. Record unclear or absent criteria as open questions. If the connector cannot access the issue, request its text or access before planning implementation.

Issue reads and local tracking are separate from Jira writes. Before an authorized transition, refresh the issue and query its available transitions. Use the transition ID offered for the issue's current state and the team's intended destination. If the intended transition is unavailable, report the current status and leave the issue there. Add or update an evidence comment only when the developer has authorized the Jira write. Link the PR, acceptance results, and available verification evidence. Closing an issue requires team-defined acceptance and supporting evidence.
