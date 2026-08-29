package management.motel.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
@Schema(description = "Product response detail")
public class ProductResponse {

    @Schema(description = "Product ID", example = "1")
    private Long id;

    @Schema(description = "Product name", example = "Heineken 330ml")
    private String name;

    @Schema(description = "Product description", example = "Long neck premium beer")
    private String description;

    @Schema(description = "Price in BRL", example = "15.50")
    private BigDecimal price;

    @Schema(description = "Current stock quantity available", example = "48")
    private Integer stockQuantity;

    @Schema(description = "Minimum stock threshold", example = "10")
    private Integer minimumStock;

    @Schema(description = "Active state flag", example = "true")
    private Boolean active;
}
