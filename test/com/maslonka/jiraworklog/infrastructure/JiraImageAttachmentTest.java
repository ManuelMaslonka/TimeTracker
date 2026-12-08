package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.JsonParser;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

public class JiraImageAttachmentTest {
    @Test
    public void exposesOnlyImageAttachmentsWithValidJiraIds() throws Exception {
        var jira = new JiraWorklogs((method, path, body) -> JsonParser.parseString(
                path.contains("/comment?") ? """
                        {"total":0,"comments":[]}
                        """ : """
                        {"key":"DEMO-1","fields":{"description":"image-example.png","attachment":[
                            {"id":"42","filename":"image-example.png","mimeType":"image/png"},
                            {"id":"43","filename":"details.pdf","mimeType":"application/pdf"},
                            {"id":"../42","filename":"invalid.png","mimeType":"image/png"}
                        ]}}
                        """));
        var issue = jira.issues().issueDetails("DEMO-1");
        assertEquals("image-example.png", issue.description());
        assertEquals(List.of(new JiraImageAttachment("42", "image-example.png")), issue.images());
    }
}
