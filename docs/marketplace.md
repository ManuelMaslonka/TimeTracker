# JetBrains Marketplace listing

## Description

Track Jira Cloud worklogs from your JetBrains IDE. Review your hours in a weekly or monthly table or timeline, and see how logged time and personal leave add up against your work capacity.

- Add, edit, and delete worklogs. Drag on the timeline to create, move, or resize entries in 15-minute increments.
- Compare daily and period totals with your work capacity. Set working hours per day and a custom period start.
- Select a country to load public holidays from Nager.Date. Saved calendars are available offline.
- Click a date header to manage vacation, medical appointments, or custom holidays. Choose a full day, half day, or specific hours.
- Browse Jira issues and open their details to read descriptions, comments, and worklogs.
- Choose from 34 interface languages. Credentials use IntelliJ Password Safe.

## Getting Started

1. Open **View → Tool Windows → Jira Worklog Tracker**.
2. Select **Connect to Jira…** and enter your Jira Cloud site URL, Atlassian account email, and API token. **Create API token** opens your Atlassian account settings.
3. Choose **Days** or **Timeline**, then **Week** or **Month**.
4. Use **Log work**, select a day cell in the table, or drag an empty time range on the timeline. Choose an issue and confirm the entry.
5. Open **Settings → Work capacity…** to set your daily hours and country. Click any date header to manage personal time off for that date.

## Custom page · User Guide

### Worklogs and Jira issues

Use the table to review hours by issue and day. Click a date cell in an issue row to manage its worklogs. In the timeline, drag to create or adjust an entry, and click its issue key to open the issue details. Worklog changes are sent to Jira in the background.

Open **Jira Issues** to browse sprint, watched, or project issues. The issue detail shows the description, comments, and worklogs. Actions such as changing the status or assignee depend on your Jira permissions.

### Work capacity and time off

Open **Settings → Work capacity…** and set the hours in a standard working day. Choose a country to download its holiday calendar. The plugin saves the calendar for offline use. Use **Settings → Refresh holidays** to fetch updated dates for the visible period.

Click a date in the table or timeline header to add, edit, or remove vacation, medical appointments, or a custom holiday. For an eight-hour workday, half a day of vacation counts as four hours. Public and custom holidays reduce the target. Hover over the totals to see the breakdown between Jira hours and credited time off.

### Language and data

Choose **Settings → Language…**, select your language, and restart the IDE. English is the default.

Your Jira API token is stored in IntelliJ Password Safe. Personal time off is kept in local plugin settings. The holiday service receives the country and year needed to look up the calendar.

## Screenshots

Captured in a separate IntelliJ IDEA instance using the built-in Islands themes and fictional Jira data.

| View | Islands Dark | Islands Light |
| --- | --- | --- |
| Weekly timesheet | [PNG](images/new-look/table.png) | [PNG](images/new-look/table-light.png) |
| Weekly timeline | [PNG](images/new-look/timeline.png) | [PNG](images/new-look/timeline-light.png) |
| Personal time off | [PNG](images/time-off.png) | [PNG](images/time-off-light.png) |
