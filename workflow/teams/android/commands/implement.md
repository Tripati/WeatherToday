# Implement

Check that the spec records developer approval and matches the Jira scope. If the working tree already has edits, use a clean checkout or coordinate isolation before changing files. For any feature or bugfix change, create the Jira-keyed branch from `develop`. Follow the [GitHub branch rules](../../../integrations/github.md). Implement only the approved tasks and write regression tests first where practical. If the fix is already present, gather evidence and identify any remaining acceptance gap before making changes.

Run the focused checks and the project verification commands from the developer guide. Fill [implementation notes](../../../shared/templates/implementation-notes.md) with actual results and gaps. Record the local stage as verified only when all required verification passes.
