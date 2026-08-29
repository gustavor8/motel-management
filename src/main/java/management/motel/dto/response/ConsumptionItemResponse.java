package management.motel.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
@Schema(description = "Consumption item detail with price snapshot")
public class ConsumptionItemResponse {

    @Schema(description = "Item ID", example = "1")
    private Long id;

    @Schema(description = "Product name", example = "Heineken 330ml")
    private String productName;

    @Schema(description = "Product ID", example = "1")
    private Long productId;

    @Schema(description = "Quantity consumed", example = "2")
    private Integer quantity;

    @Schema(description = "Snapshot unit price at time of consumption", example = "15.50")
    private BigDecimal unitPrice;

    @Schema(description = "Calculated item subtotal (quantity * unitPrice)", example = "31.00")
    private BigDecimal subtotal;
}
