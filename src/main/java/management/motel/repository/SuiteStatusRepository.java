package management.motel.repository;

import management.motel.entity.SuiteStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SuiteStatusRepository extends JpaRepository<SuiteStatus, Long> {
    Optional<SuiteStatus> findByCode(String code);
}
