package com.maslonka.jiraworklog.infrastructure;

public record JiraSprintChoice(long id, String name, String board, String state) {
    @Override public String toString() { return name + " · " + board; }
}
