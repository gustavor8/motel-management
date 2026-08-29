package management.motel.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Stock movement entry/exit manual request")
public class StockMovementRequest {

    @NotNull
    @Schema(description = "ID of target product", example = "3")
    private Long productId;

    @NotNull
    @Positive
    @Schema(description = "Quantity to add or subtract", example = "24")
    private Integer quantity;

    @NotBlank
    @Size(max = 500)
    @Schema(description = "Reason or description for inventory change", example = "New supplier delivery batch #481")
    private String reason;
}
