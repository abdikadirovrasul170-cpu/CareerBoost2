package kz.careerboost.patterns.observer;

public record ResumeChangedEvent(
        Long resumeId,
        String action
) {
}