package com.maslonka.jiraworklog.domain;

import static com.maslonka.jiraworklog.i18n.Texts.text;

import java.util.List;

public record TaskState(String key, String phase, String updated, List<Step> steps) {
    public TaskState {
        steps = steps == null ? List.of() : List.copyOf(steps);
    }

    public String progress() {
        if (steps().isEmpty()) {
            return "—";
        }
        return steps().stream().filter(Step::done).count() + "/" + steps().size();
    }

    public String currentStep() {
        return steps().stream().filter(step -> !step.done()).findFirst()
                .map(step -> step.n + ". " + step.title
                        + ("blocked".equals(step.status) ? text("blocked") : ""))
                .orElse("—");
    }

    public enum ProgressTone { COMPLETE, ACTIVE, WAITING, BLOCKED }

    public ProgressTone progressTone() {
        if (steps().stream().anyMatch(step -> "blocked".equals(step.status))) {
            return ProgressTone.BLOCKED;
        }
        if ("done".equals(phase) || (!steps().isEmpty() && steps().stream().allMatch(Step::done))) {
            return ProgressTone.COMPLETE;
        }
        return switch (phase) {
            case "analysis", "implement", "verify", "review" -> ProgressTone.ACTIVE;
            default -> ProgressTone.WAITING;
        };
    }

    public record Step(int n, String title, String status) {
        boolean done() {
            return "done".equals(status);
        }
    }
}
