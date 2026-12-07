package com.maslonka.jiraworklog.ui;

import org.junit.Test;

import static org.junit.Assert.*;

public class JiraEstimateDialogTest {
    @Test
    public void normalizesChangedEstimatesAndPreservesUnchangedValues() {
        assertEquals("90m", JiraEstimateInput.changedValue("1H30M", "2h"));
        assertEquals("0m", JiraEstimateInput.changedValue("0h", "2h"));
        assertNull(JiraEstimateInput.changedValue("", "2h"));
        assertNull(JiraEstimateInput.changedValue("2h 5s", "2h 5s"));
        assertThrows(IllegalArgumentException.class, () -> JiraEstimateInput.changedValue("-1h", ""));
    }
}
