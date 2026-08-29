package management.motel.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@Schema(description = "Consumption response details")
public class ConsumptionResponse {

    @Schema(description = "Consumption record ID", example = "1")
    private Long id;

    @Schema(description = "Total consumption value in BRL", example = "31.00")
    private BigDecimal totalValue;

    @Schema(description = "List of consumption items")
    private List<ConsumptionItemResponse> items;
}
