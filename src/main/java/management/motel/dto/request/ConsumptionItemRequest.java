package management.motel.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
@Schema(description = "Add consumption item request")
public class ConsumptionItemRequest {

    @NotNull
    @Schema(description = "ID of product consumed", example = "5")
    private Long productId;

    @NotNull
    @Positive
    @Schema(description = "Quantity consumed", example = "2")
    private Integer quantity;
}
