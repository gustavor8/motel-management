package management.motel.repository;

import management.motel.entity.SuiteType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SuiteTypeRepository extends JpaRepository<SuiteType, Long> {
    Optional<SuiteType> findByCode(String code);
    List<SuiteType> findAllByActiveTrue();
}
