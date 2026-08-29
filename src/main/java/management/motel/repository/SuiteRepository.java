package management.motel.repository;

import management.motel.entity.Suite;
import management.motel.entity.SuiteStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface SuiteRepository extends JpaRepository<Suite, Long>, JpaSpecificationExecutor<Suite> {
    Optional<Suite> findByIdAndActiveTrue(Long id);
    List<Suite> findAllByActiveTrue();
    List<Suite> findAllByActiveTrueAndStatus(SuiteStatus status);
    boolean existsByNumber(Integer number);
    Optional<Suite> findByNumber(Integer number);

    long countByActiveTrue();
    long countByStatus_CodeIgnoreCaseAndActiveTrue(String statusCode);
}
