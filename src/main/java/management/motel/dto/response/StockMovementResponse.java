package management.motel.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Stock movement audit log record")
public class StockMovementResponse {

    @Schema(description = "Stock movement record ID", example = "1")
    private Long id;

    @Schema(description = "Product name", example = "Heineken 330ml")
    private String productName;

    @Schema(description = "Product ID", example = "1")
    private Long productId;

    @Schema(description = "Movement type code (ENTRY, EXIT)", example = "ENTRY")
    private String type;

    @Schema(description = "Quantity added or removed", example = "24")
    private Integer quantity;

    @Schema(description = "Reason or description", example = "Supplier delivery")
    private String reason;

    @Schema(description = "Employee responsible for movement", example = "John Doe")
    private String employeeName;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Schema(description = "Date and time formatted as dd/MM/yyyy HH:mm", example = "28/08/2026 10:15", type = "string")
    private LocalDateTime dateTime;
}
