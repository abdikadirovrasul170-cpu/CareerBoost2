package kz.careerboost.patterns.strategy;

import org.springframework.stereotype.Component;

import kz.careerboost.model.Resume;

@Component("CLASSIC")
public class ClassicTemplateStrategy implements ResumeTemplateStrategy {

    @Override
    public String render(Resume resume) {
        return """
                CLASSIC RESUME
                -------------------------
                Аты-жөні: %s
                Лауазым: %s
                Email: %s
                Қысқаша ақпарат: %s
                Дағдылар: %s
                """.formatted(
                resume.getFullName(),
                resume.getTitle(),
                resume.getEmail(),
                resume.getSummary(),
                resume.getSkills()
        );
    }
}