package kz.careerboost.patterns.strategy;

import org.springframework.stereotype.Component;

import kz.careerboost.model.Resume;

@Component("MODERN")
public class ModernTemplateStrategy implements ResumeTemplateStrategy {

    @Override
    public String render(Resume resume) {
        return """
                ★ MODERN RESUME ★
                =========================
                %s
                %s
                Байланыс: %s

                ABOUT ME
                %s

                MY SKILLS
                %s
                =========================
                """.formatted(
                resume.getFullName(),
                resume.getTitle(),
                resume.getEmail(),
                resume.getSummary(),
                resume.getSkills()
        );
    }
}