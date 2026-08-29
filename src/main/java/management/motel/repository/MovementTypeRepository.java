package management.motel.repository;

import management.motel.entity.MovementType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MovementTypeRepository extends JpaRepository<MovementType, Long> {
    Optional<MovementType> findByCode(String code);
}
