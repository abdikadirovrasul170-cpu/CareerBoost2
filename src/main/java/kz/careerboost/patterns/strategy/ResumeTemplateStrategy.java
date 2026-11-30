package kz.careerboost.patterns.strategy;

import kz.careerboost.model.Resume;

public interface ResumeTemplateStrategy {

    String render(Resume resume);
}