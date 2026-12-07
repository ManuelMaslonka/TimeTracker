package com.maslonka.jiraworklog.infrastructure;


import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertTrue;


public class JiraSiteValidationTest {
    @Test
    public void rejectsUnsupportedJiraSites() {
        for (String invalidSite : java.util.List.of("http://sample.atlassian.net", "https://sample.atlassian.net:443",
                "https://sample.atlassian.net/browse", "https://sample.atlassian.net?query=value")) {
            boolean rejected = false;
            try {
                JiraWorklogs.site(invalidSite);
            } catch (IllegalArgumentException _) {
                rejected = true;
            }
            assertTrue(invalidSite, rejected);
        }
    }

    private static void assertInvalidSites() {
        for (String invalidSite : java.util.List.of("http://sample.atlassian.net",
                "https://sample.atlassian.net:443", "https://sample.atlassian.net/browse",
                "https://sample.atlassian.net?query=value")) {
            boolean rejected = false;
            try {
                JiraWorklogs.site(invalidSite);
            } catch (IllegalArgumentException _) {
                rejected = true;
            }
            assertTrue(invalidSite, rejected);
        }
    }
}
