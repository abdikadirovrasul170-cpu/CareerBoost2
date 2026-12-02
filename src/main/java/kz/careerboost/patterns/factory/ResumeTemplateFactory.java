package kz.careerboost.patterns.factory;

import java.util.Map;

import org.springframework.stereotype.Component;

import kz.careerboost.patterns.strategy.ResumeTemplateStrategy;

@Component
public class ResumeTemplateFactory {

    private final Map<String, ResumeTemplateStrategy> strategies;

    public ResumeTemplateFactory(
            Map<String, ResumeTemplateStrategy> strategies) {
        this.strategies = strategies;
    }

    public ResumeTemplateStrategy getTemplate(String templateType) {

        ResumeTemplateStrategy strategy =
                strategies.get(templateType.toUpperCase());

        if (strategy == null) {
            throw new IllegalArgumentException(
                    "Белгісіз резюме шаблоны: " + templateType
            );
        }

        return strategy;
    }
}