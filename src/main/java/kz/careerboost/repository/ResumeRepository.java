

package kz.careerboost.web.resume;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findAllByOwnerId(Long ownerId);
    List<Resume> findAllByOrderByIdDesc();
}
