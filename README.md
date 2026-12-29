# Jira Worklog Tracker

Track your Jira Cloud worklogs in IntelliJ IDEA. Review weekly and monthly hours in a table or timeline, and add, edit, or delete entries from the tool window.

![Weekly timesheet showing Jira issue summaries, daily hours, and totals](docs/images/new-look/table.png)

## Getting started

1. Install **Jira Worklog Tracker** from **Settings → Plugins**, or install a build ZIP using **Install Plugin from Disk**.
2. Open **View → Tool Windows → Jira Worklog Tracker** and select **Connect to Jira…**.
3. Enter your Jira Cloud URL (for example, `https://your-team.atlassian.net`), Atlassian account email, and an API token for Basic Auth. **Create API token** opens your Atlassian account’s token settings.
4. Choose **Days** for the hours of each day or **Timeline** for the time of day, and **Week** or **Month** for the period. In the days of a month, **Table** switches to hours by issue. **Start date…** opens the calendar. **Today** returns to the current week or month.

## Logging time

- **Table:** Select a populated day cell to see its worklogs. Add an entry from an empty cell or use **+ Log work**. Open an existing entry to edit or delete it.
- **Timeline:** Drag over an empty time slot to create an entry. Drag an existing block to move it, or drag its bottom edge to change the end time. Times snap to 15-minute intervals. Review and confirm the change before submitting it.
- **Issue picker:** Choose from issues assigned to you or search accessible Jira issues by key or summary.
- **Duration:** Enter a range or a duration such as `1h 30m`, `1H30M`, or `45m`. The table shows exact durations such as `1h 30m`. The report uses the Europe/Bratislava time zone.

![Weekly timeline showing worklog blocks by day and time](docs/images/new-look/timeline.png)

## Work capacity and time off

Open **Settings → Work capacity…** to set your daily working hours and choose a country. The plugin downloads the public holiday calendar from Nager.Date and saves it for offline use. Use **Settings → Refresh holidays** to refresh the visible period.

Click a date header in either view to add, edit, or delete vacation, a medical appointment, or a custom holiday. Choose a full day, half day, or a specific duration. Vacation and medical leave count toward the working-hours target, and holidays reduce the target. Hover over a total to see the Jira and time-off breakdown.

![Personal time-off entries with full-day and partial-day durations](docs/images/time-off.png)

## Jira Issues

Open **Jira Issues** to see separate tables for active sprints, future sprints, watched issues, and your assigned issues in a project. Enter a Jira project key and press Enter to load the project section. Click an issue key or press Enter on a selected row to open the detail pane beside the lists in a wide tool window or below them in a narrow one. Use the **Issue detail** selector to choose a fixed position. Read the description and comments, copy the issue as text, search for an assignee, or change its status. Severity appears when Jira provides that field. The status dialog lists available transitions that do not require additional input.

## Settings and privacy

Open the gear menu to change the Jira connection, select a language, or configure the optional **Progress** tab. English is the default, with 33 additional interface languages under **Language**. Restart the IDE to apply a language change.

The Progress tab reads local `<ISSUE-KEY>/state.json` files from a folder you choose. Windows, Linux, and macOS paths use the same folder picker.

IntelliJ Password Safe stores the API token. To keep it across restarts, enable persistent password storage in the IDE. Worklog requests go to the configured Jira Cloud site. Public holiday lookups go to Nager.Date using the selected country and year. Personal time off is kept in local settings.

## Build and release

With JDK 25, run `./gradlew clean test buildPlugin verifyPlugin` on macOS or Linux, or `gradlew.bat clean test buildPlugin verifyPlugin` on Windows. The installable ZIP is `build/distributions/jira-worklog-tracker.zip`.

[The CI workflow](.github/workflows/ci.yml) builds and tests the plugin on Linux and Windows on every push to `develop` and on pull requests. The Linux job runs Plugin Verifier and attaches the ZIP.

For the first Marketplace release, [upload the ZIP manually](https://plugins.jetbrains.com/plugin/add). For later releases, configure the GitHub Actions secret `JETBRAINS_MARKETPLACE_TOKEN` using a [Marketplace publishing token](https://plugins.jetbrains.com/author/me/tokens). Open **Actions → Release Jira Worklog Tracker → Run workflow** and select a version. Choose `develop` when the latest release workflow is on that branch. If you only need a build, run **Test Jira Worklog Tracker**.

| Option | Result from `1.9.0` |
| --- | --- |
| `current` | Submit `1.9.0` |
| `patch` | Submit `1.9.1` |
| `minor` | Submit `1.10.0` |
| `major` | Submit `2.0.0` |

The release workflow can run from `master` or `develop`. It prepares a merge of `develop` into `master`, applies the version choice, and tests that exact commit. Once checks pass, it pushes `master` and its matching tag together and submits the verified ZIP to Marketplace. If the upload fails after the tag is created, rerun the failed job to retry the same release.

[Marketplace listing copy and screenshots](docs/marketplace.md)
