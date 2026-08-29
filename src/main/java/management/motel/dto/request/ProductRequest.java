package management.motel.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Product creation and update request")
public class ProductRequest {

    @NotBlank
    @Size(max = 150)
    @Schema(description = "Product name", example = "Heineken 330ml")
    private String name;

    @Size(max = 500)
    @Schema(description = "Product description", example = "Long neck premium beer")
    private String description;

    @NotNull
    @Positive
    @Schema(description = "Selling price in BRL", example = "15.50")
    private BigDecimal price;

    @NotNull
    @PositiveOrZero
    @Schema(description = "Current available stock quantity", example = "48")
    private Integer stockQuantity;

    @NotNull
    @PositiveOrZero
    @Schema(description = "Minimum stock threshold for alerts", example = "10")
    private Integer minimumStock;
}
