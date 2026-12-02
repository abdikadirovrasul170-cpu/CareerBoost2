
package kz.careerboost.service;

import kz.careerboost.dto.ResumeRequest;
import kz.careerboost.dto.ResumeResponse;
import kz.careerboost.model.AppUser;
import kz.careerboost.model.Resume;
import kz.careerboost.repository.ResumeRepository;
import kz.careerboost.repository.UserRepository;

import kz.careerboost.patterns.observer.ResumeChangedEvent;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResumeService {

    private final ResumeRepository resumes;
    private final UserRepository users;
    private final ApplicationEventPublisher events;

    public ResumeService(
            ResumeRepository resumes,
            UserRepository users,
            ApplicationEventPublisher events
    ) {
        this.resumes = resumes;
        this.users = users;
        this.events = events;
    }

    public ResumeResponse create(
            ResumeRequest req,
            String email
    ) {

        AppUser owner = users.findByEmail(email)
                .orElseThrow();

        Resume resume = resumes.save(
                new Resume(
                        req.title(),
                        req.fullName(),
                        req.email(),
                        req.summary(),
                        req.skills(),
                        owner
                )
        );

        events.publishEvent(
                new ResumeChangedEvent(
                        resume.getId(),
                        "CREATED"
                )
        );

        return toResponse(resume);
    }

    public List<ResumeResponse> getMine(String email) {

        return resumes.findAllByOwnerEmail(email)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ResumeResponse update(
            Long id,
            ResumeRequest req,
            String email
    ) {

        Resume resume = findOwned(id, email);

        resume.setTitle(req.title());
        resume.setFullName(req.fullName());
        resume.setEmail(req.email());
        resume.setSummary(req.summary());
        resume.setSkills(req.skills());

        resume = resumes.save(resume);

        events.publishEvent(
                new ResumeChangedEvent(
                        resume.getId(),
                        "UPDATED"
                )
        );

        return toResponse(resume);
    }

    public void delete(Long id, String email) {

        Resume resume = findOwned(id, email);

        resumes.delete(resume);

        events.publishEvent(
                new ResumeChangedEvent(id, "DELETED")
        );
    }

    private Resume findOwned(Long id, String email) {

        return resumes.findByIdAndOwnerEmail(id, email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Resume not found"
                        )
                );
    }

    private ResumeResponse toResponse(Resume resume) {

        return new ResumeResponse(
                resume.getId(),
                resume.getTitle(),
                resume.getFullName(),
                resume.getEmail(),
                resume.getSummary(),
                resume.getSkills(),
                resume.getOwner().getEmail()
        );
    }
}
