package com.maslonka.jiraworklog.infrastructure;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import com.google.gson.Gson;
import com.maslonka.jiraworklog.application.WorklogGateway;
import com.maslonka.jiraworklog.domain.WorklogDuration;
import com.maslonka.jiraworklog.domain.WorklogEntry;
import com.maslonka.jiraworklog.domain.WorklogInterval;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import com.maslonka.jiraworklog.domain.WorklogReport;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class JiraWorklogs implements WorklogGateway {
    private static final String ACCOUNT_ID_FIELD = "accountId";
    private static final String NEXT_PAGE_TOKEN_FIELD = "nextPageToken";
    private static final Gson GSON = new Gson();
    private static final DateTimeFormatter JIRA_DATE = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSSZ");
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final Transport transport;

    JiraWorklogs(Transport transport) {
        this.transport = transport;
    }

    public static String site(String value) {
        URI uri = URI.create(value.strip());
        String host = uri.getHost();
        if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null
                || !host.toLowerCase(java.util.Locale.ROOT).endsWith(".atlassian.net")
                || uri.getRawUserInfo() != null || uri.getPort() != -1 || uri.getRawQuery() != null
                || uri.getRawFragment() != null || !Set.of("", "/").contains(uri.getRawPath())) {
            throw new IllegalArgumentException(text("enter.a.jira.cloud.url.such.as.https.company.atlassian.net"));
        }
        return "https://" + host.toLowerCase(java.util.Locale.ROOT);
    }

    public static JiraWorklogs connect(String url, String email, String token) {
        String base = site(url);
        String auth = Base64.getEncoder().encodeToString((email + ":" + token).getBytes(StandardCharsets.UTF_8));
        return new JiraWorklogs((method, path, body) -> {
            var request = HttpRequest.newBuilder(URI.create(base + "/rest/api/3" + path))
                    .timeout(Duration.ofSeconds(20))
                    .header("Accept", "application/json")
                    .header("Authorization", "Basic " + auth);
            if (body == null) {
                request.method(method, HttpRequest.BodyPublishers.noBody());
            } else {
                request.header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body));
            }
            var response = HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new HttpFailure(response.statusCode());
            }
            return response.statusCode() == 204 ? null : GSON.fromJson(response.body(), JsonElement.class);
        });
    }

    @Override
    public WorklogReport report(WorklogPeriod period) throws IOException, InterruptedException {
        LocalDate first = period.start();
        LocalDate end = period.end();
        String account = readObject("/myself").get(ACCOUNT_ID_FIELD).getAsString();
        String jql = "worklogAuthor = currentUser() AND worklogDate >= \"" + first.minusDays(1)
                + "\" AND worklogDate < \"" + end.plusDays(1) + "\" ORDER BY key ASC";
        List<WorklogReport.Issue> rows = new ArrayList<>();
        Set<String> issues = new HashSet<>();
        readReportPages(jql, account, first, end, rows, issues);
        return new WorklogReport(rows);
    }

    private void readReportPages(String jql, String account, LocalDate first, LocalDate end,
                                 List<WorklogReport.Issue> rows, Set<String> issues)
            throws IOException, InterruptedException {
        Set<String> pages = new HashSet<>();
        String token = null;
        do {
            var page = readObject(searchPath(jql, 50, token));
            addReportIssues(page.getAsJsonArray("issues"), account, first, end, rows, issues);
            token = nextPageToken(page);
            if (token != null && !pages.add(token)) {
                throw new IOException(text("jira.returned.the.same.page.of.results.twice"));
            }
        } while (token != null && !token.isEmpty());
    }

    private void addReportIssues(JsonArray pageIssues, String account, LocalDate first, LocalDate end,
                                 List<WorklogReport.Issue> rows, Set<String> issues)
            throws IOException, InterruptedException {
        for (JsonElement element : pageIssues) {
            var issue = element.getAsJsonObject();
            String key = issue.get("key").getAsString();
            if (issues.add(key)) {
                String summary = issue.getAsJsonObject("fields").get("summary").getAsString();
                var logs = readIssue(key, account, first, end);
                if (!logs.isEmpty()) {
                    rows.add(new WorklogReport.Issue(key, summary, logs));
                }
            }
        }
    }

    private List<WorklogEntry> readIssue(String key, String account, LocalDate first, LocalDate end)
            throws IOException, InterruptedException {
        List<WorklogEntry> entries = new ArrayList<>();
        int start = 0;
        int total;
        long after = first.atStartOfDay(WorklogPeriod.ZONE).toInstant().toEpochMilli();
        long before = end.atStartOfDay(WorklogPeriod.ZONE).toInstant().toEpochMilli();
        boolean hasMore;
        do {
            var page = readObject(issuePath(key) + "?maxResults=100&startAt=" + start
                    + "&startedAfter=" + (after - 1) + "&startedBefore=" + before);
            JsonArray worklogs = page.getAsJsonArray("worklogs");
            addWorklogs(worklogs, account, first, end, entries);
            start += worklogs.size();
            total = page.get("total").getAsInt();
            hasMore = !worklogs.isEmpty() && start < total;
        } while (hasMore);
        return List.copyOf(entries);
    }

    private static void addWorklogs(JsonArray worklogs, String account, LocalDate first, LocalDate end,
                                    List<WorklogEntry> entries) {
        for (JsonElement element : worklogs) {
            var log = element.getAsJsonObject();
            var author = log.getAsJsonObject("author");
            if (author.has(ACCOUNT_ID_FIELD) && account.equals(author.get(ACCOUNT_ID_FIELD).getAsString())) {
                var entry = new WorklogEntry(log.get("id").getAsString(),
                        OffsetDateTime.parse(log.get("started").getAsString(), JIRA_DATE),
                        new WorklogDuration(log.get("timeSpentSeconds").getAsLong()));
                if (!entry.day().isBefore(first) && entry.day().isBefore(end)) {
                    entries.add(entry);
                }
            }
        }
    }

    @Override
    public List<IssueMatch> findIssues(String query) throws IOException, InterruptedException {
        String text = query.strip().replaceAll("\\p{Cntrl}", " ");
        if (text.length() > 120) {
            throw new IllegalArgumentException(text("enter.an.issue.key.or.summary.up.to.120.characters"));
        }
        String upper = text.toUpperCase(java.util.Locale.ROOT);
        String escaped = text.replace("\\", "\\\\").replace("\"", "\\\"");
        String filter;
        if (text.isBlank()) {
            filter = "assignee = currentUser() ORDER BY updated DESC, key ASC";
        } else if (upper.matches("[A-Z][A-Z0-9_]*-[1-9]\\d*")) {
            filter = "key = \"" + upper + "\"";
        } else {
            filter = "text ~ \"" + escaped + "\" ORDER BY updated DESC";
        }

        var matches = new java.util.LinkedHashMap<String, IssueMatch>();
        Set<String> pages = new HashSet<>();
        String token = null;
        do {
            String path = searchPath(filter, 30, token);
            var page = readObject(path);
            for (JsonElement element : page.getAsJsonArray("issues")) {
                var issue = element.getAsJsonObject();
                String key = issue.get("key").getAsString();
                matches.putIfAbsent(key, new IssueMatch(key, issue.getAsJsonObject("fields").get("summary").getAsString()));
            }
            token = nextPageToken(page);
            if (token != null && !pages.add(token)) {
                throw new IOException(text("jira.returned.the.same.page.of.results.twice"));
            }
        } while (token != null && !token.isEmpty());
        return List.copyOf(matches.values());
    }

    private JsonObject readObject(String path) throws IOException, InterruptedException {
        return transport.request("GET", path, null).getAsJsonObject();
    }

    public IssueDetails issueDetails(String key) throws IOException, InterruptedException {
        return JiraIssueDetails.read(transport, issueResource(key));
    }

    public List<IssueReference> epicChildren(String key) throws IOException, InterruptedException {
        WorklogReport.validateIssueKey(key);
        String jql = "parent = \"" + key + "\" ORDER BY key ASC";
        var children = new java.util.LinkedHashMap<String, IssueReference>();
        var tokens = new HashSet<String>();
        String token = null;
        do {
            var page = dashboardIssues(jql, token);
            for (var child : page.issues()) {
                children.putIfAbsent(child.key(), new IssueReference(child.key(), child.summary(), child.status()));
            }
            token = page.nextToken();
            if (token != null && !tokens.add(token)) throw new IOException("Unexpected Jira issue page");
        } while (token != null);
        return List.copyOf(children.values());
    }

    public record IssueReference(String key, String summary, String status) {}
    public record IssueLink(String relationship, IssueReference issue) {}
    public record IssueConnections(IssueReference parent, boolean parentIsEpic, boolean epic,
                                   List<IssueLink> links, List<IssueReference> subtasks) {}

    public void addComment(String key, String body) throws IOException, InterruptedException {
        if (body.isBlank()) throw new IllegalArgumentException("The comment must not be blank.");
        var paragraphs = body.split("\\R", -1);
        var content = new ArrayList<Map<String, Object>>();
        for (String line : paragraphs) {
            content.add(Map.of("type", "paragraph", "content", line.isEmpty() ? List.of()
                    : List.of(Map.of("type", "text", "text", line))));
        }
        transport.request("POST", issueResource(key) + "/comment",
                GSON.toJson(Map.of("body", Map.of("type", "doc", "version", 1, "content", content))));
    }

    public List<IssueWorklog> issueWorklogs(String key) throws IOException, InterruptedException {
        var times = new ArrayList<IssueWorklog>();
        var seen = new HashSet<String>();
        int start = 0;
        while (true) {
            var page = readObject(issuePath(key) + "?maxResults=100&startAt=" + start);
            var worklogs = page.getAsJsonArray("worklogs");
            if (page.has("startAt") && page.get("startAt").getAsInt() != start) {
                throw new IOException("Unexpected Jira worklog page");
            }
            for (var item : worklogs) {
                var log = item.getAsJsonObject();
                if (!seen.add(log.get("id").getAsString())) continue;
                var author = log.getAsJsonObject("author");
                String name = author == null ? "" : JiraIssueDetails.value(author, "displayName");
                long seconds = log.get("timeSpentSeconds").getAsLong();
                times.add(new IssueWorklog(name, OffsetDateTime.parse(log.get("started").getAsString(), JIRA_DATE), seconds));
            }
            start += worklogs.size();
            if (start >= page.get("total").getAsInt()) {
                times.sort(java.util.Comparator.comparing((IssueWorklog entry) -> entry.started().toInstant()).reversed());
                return List.copyOf(times);
            }
            if (worklogs.isEmpty()) throw new IOException("Incomplete Jira worklog page");
        }
    }

    public record IssueWorklog(String author, OffsetDateTime started, long seconds) {}

    public List<AssignableUser> assignableUsers(String key, String query) throws IOException, InterruptedException {
        WorklogReport.validateIssueKey(key);
        var users = transport.request("GET", "/user/assignable/search?issueKey=" + encode(key)
                + "&maxResults=50&query=" + encode(query), null).getAsJsonArray();
        var result = new ArrayList<AssignableUser>();
        for (var entry : users) {
            var user = entry.getAsJsonObject();
            String id = JiraIssueDetails.value(user, "accountId");
            if (!id.isBlank() && flag(user, "active")) {
                result.add(new AssignableUser(id, JiraIssueDetails.value(user, "displayName"),
                        JiraIssueDetails.value(user, "emailAddress")));
            }
        }
        return List.copyOf(result);
    }

    public void assignIssue(String key, AssignableUser user) throws IOException, InterruptedException {
        transport.request("PUT", issueResource(key) + "/assignee", GSON.toJson(Map.of("accountId", user.accountId())));
    }

    private static String issueResource(String key) {
        WorklogReport.validateIssueKey(key);
        return "/issue/" + key;
    }

    public record AssignableUser(String accountId, String name, String email) {
        @Override public String toString() { return email.isBlank() ? name : name + " · " + email; }
    }

    public record IssueDetails(String key, String summary, String description, String type, String priority,
                               String status, String statusCategory, String assignee, String severity, String reporter, String created,
                               String labels, String components, List<IssueComment> comments, Long originalSeconds, Long remainingSeconds, IssueConnections connections, Long loggedSeconds) {}

    public record IssueComment(String author, String created, String body) {}

    public List<IssueTransition> issueTransitions(String key) throws IOException, InterruptedException {
        var response = readObject(transitionPath(key) + "?expand=transitions.fields");
        var transitions = new ArrayList<IssueTransition>();
        for (JsonElement element : response.getAsJsonArray("transitions")) {
            var transition = element.getAsJsonObject();
            var fields = transition.getAsJsonObject("fields");
            boolean needsInput = fields != null && fields.entrySet().stream().anyMatch(entry -> {
                var field = entry.getValue().getAsJsonObject();
                return flag(field, "required") && !flag(field, "hasDefaultValue");
            });
            transitions.add(new IssueTransition(transition.get("id").getAsString(),
                    transition.get("name").getAsString(), fieldName(transition, "to"), needsInput));
        }
        return List.copyOf(transitions);
    }

    public void transitionIssue(String key, IssueTransition transition) throws IOException, InterruptedException {
        transport.request("POST", transitionPath(key), GSON.toJson(Map.of("transition", Map.of("id", transition.id()))));
    }

    private static boolean flag(JsonObject value, String key) {
        var flag = value.get(key);
        return flag != null && !flag.isJsonNull() && flag.getAsBoolean();
    }

    private static String transitionPath(String key) {
        WorklogReport.validateIssueKey(key);
        return "/issue/" + key + "/transitions";
    }

    public record IssueTransition(String id, String action, String targetStatus, boolean needsInput) {
        @Override public String toString() { return action + " → " + targetStatus; }
    }

    public IssuePage dashboardIssues(String jql, String token) throws IOException, InterruptedException {
        var page = readObject(searchPath(jql, 30, token, "summary,issuetype,priority,status,timeestimate"));
        var issues = new ArrayList<DashboardIssue>();
        for (JsonElement element : page.getAsJsonArray("issues")) {
            var issue = element.getAsJsonObject();
            var fields = issue.getAsJsonObject("fields");
            var estimate = fields.get("timeestimate");
            String key = issue.get("key").getAsString();
            WorklogReport.validateIssueKey(key);
            issues.add(new DashboardIssue(key, fields.get("summary").getAsString(),
                    fieldName(fields, "issuetype"), fieldName(fields, "priority"), fieldName(fields, "status"),
                    estimate == null || estimate.isJsonNull() ? null : estimate.getAsLong()));
        }
        var next = nextPageToken(page);
        return new IssuePage(List.copyOf(issues), next == null || next.isBlank() || next.equals(token) ? null : next);
    }

    private static String fieldName(JsonObject fields, String field) {
        var value = fields.get(field);
        return value == null || value.isJsonNull() ? "" : value.getAsJsonObject().get("name").getAsString();
    }

    public record DashboardIssue(String key, String summary, String type, String priority, String status,
                                 Long remainingSeconds) {}

    public record IssuePage(List<DashboardIssue> issues, String nextToken) {}

    @Override
    public void add(String key, WorklogInterval interval) throws IOException, InterruptedException {
        transport.request("POST", issuePath(key) + "?adjustEstimate=leave", intervalBody(interval));
    }

    @Override
    public void update(String key, WorklogEntry entry, WorklogInterval interval) throws IOException, InterruptedException {
        transport.request("PUT", editPath(key, entry), intervalBody(interval));
    }

    private static String intervalBody(WorklogInterval interval) {
        return GSON.toJson(Map.of("started", interval.start().format(JIRA_DATE),
                "timeSpentSeconds", interval.duration().seconds()));
    }

    @Override
    public void delete(String key, WorklogEntry entry) throws IOException, InterruptedException {
        transport.request("DELETE", editPath(key, entry), null);
    }

    private static String editPath(String key, WorklogEntry entry) {
        if (!entry.id().matches("\\d+")) {
            throw new IllegalArgumentException(text("invalid.worklog.id"));
        }
        return issuePath(key) + "/" + entry.id() + "?adjustEstimate=leave";
    }

    static String issuePath(String key) {
        WorklogReport.validateIssueKey(key);
        return "/issue/" + key + "/worklog";
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String searchPath(String jql, int maxResults, String token) {
        return searchPath(jql, maxResults, token, "summary");
    }

    private static String searchPath(String jql, int maxResults, String token, String fields) {
        String path = "/search/jql?fields=" + fields + "&maxResults=" + maxResults + "&jql=" + encode(jql);
        return token == null ? path : path + "&" + NEXT_PAGE_TOKEN_FIELD + "=" + encode(token);
    }

    private static String nextPageToken(JsonObject page) {
        var next = page.get(NEXT_PAGE_TOKEN_FIELD);
        return next == null || next.isJsonNull() ? null : next.getAsString();
    }

    interface Transport {
        JsonElement request(String method, String path, String body) throws IOException, InterruptedException;
    }
    public static final class HttpFailure extends IOException {
        private final int statusCode;

        private HttpFailure(int statusCode) {
            super(text("jira.http") + statusCode + ".");
            this.statusCode = statusCode;
        }

        public int statusCode() {
            return statusCode;
        }
    }
}
