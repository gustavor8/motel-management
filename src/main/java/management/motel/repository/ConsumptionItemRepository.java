package management.motel.repository;

import management.motel.entity.ConsumptionItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsumptionItemRepository extends JpaRepository<ConsumptionItem, Long> {
}
