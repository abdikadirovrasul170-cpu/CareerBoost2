package kz.careerboost.web.resume;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;

import kz.careerboost.web.auth.Account;
import kz.careerboost.web.auth.AccountRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeRepository repository;
    private final AccountRepository accounts;
    private final List<ResumeTemplateStrategy> templates;

    public ResumeController(
            ResumeRepository repository,
            AccountRepository accounts,
            List<ResumeTemplateStrategy> templates) {
        this.repository = repository;
        this.accounts = accounts;
        this.templates = templates;
    }

    @GetMapping
    public List<Resume> all(HttpSession session) {
        Account account = currentAccount(session);

        if ("EMPLOYER".equals(account.getRole())) {
            return repository.findAllByOrderByIdDesc();
        }

        return repository.findAllByOwnerId(account.getId());
    }

    @GetMapping("/{id}")
    public Resume one(@PathVariable Long id, HttpSession session) {
        Account account = currentAccount(session);
        Resume resume = find(id);

        if ("CANDIDATE".equals(account.getRole())
                && !account.getId().equals(resume.getOwnerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        return resume;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Resume create(
            @Valid @RequestBody Resume resume,
            HttpSession session) {

        Account account = currentAccount(session);

        if (!"CANDIDATE".equals(account.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only candidates can create resumes");
        }

        normalizeTemplate(resume);
        resume.setId(null);
        resume.setOwnerId(account.getId());

        return repository.save(resume);
    }

    @PutMapping("/{id}")
    public Resume update(
            @PathVariable Long id,
            @Valid @RequestBody Resume input,
            HttpSession session) {

        Account account = currentAccount(session);
        Resume current = find(id);

        checkOwner(account, current);

        current.setTitle(input.getTitle());
        current.setFullName(input.getFullName());
        current.setEmail(input.getEmail());
        current.setPhone(input.getPhone());
        current.setSummary(input.getSummary());
        current.setSkills(input.getSkills());
        current.setExperience(input.getExperience());
        current.setEducation(input.getEducation());
        current.setTemplate(input.getTemplate());

        normalizeTemplate(current);

        return repository.save(current);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, HttpSession session) {
        Account account = currentAccount(session);
        Resume resume = find(id);

        checkOwner(account, resume);
        repository.delete(resume);
    }

    private Account currentAccount(HttpSession session) {
        Object id = session.getAttribute("accountId");

        if (!(id instanceof Long accountId)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please sign in first");
        }

        return accounts.findById(accountId).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Session expired"));
    }

    private void checkOwner(Account account, Resume resume) {
        if (!"CANDIDATE".equals(account.getRole())
                || !account.getId().equals(resume.getOwnerId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }
    }

    private Resume find(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found"));
    }

    private void normalizeTemplate(Resume resume) {
        boolean supported = templates.stream()
                .anyMatch(t -> t.templateName().equals(resume.getTemplate()));

        if (!supported) {
            resume.setTemplate("modern");
        }
    }
}
