package management.motel.dto.request.filter;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Criteria filter parameters for products query")
public class ProductFilterRequest {

    @Size(max = 150)
    @Schema(description = "Filter by product name (partial match)", example = "Beer")
    private String name;

    @Size(max = 500)
    @Schema(description = "Filter by description (partial match)", example = "neck")
    private String description;

    @Positive
    @Schema(description = "Filter by minimum price", example = "5.00")
    private BigDecimal minPrice;

    @Positive
    @Schema(description = "Filter by maximum price", example = "50.00")
    private BigDecimal maxPrice;

    @Schema(description = "Filter only products where stockQuantity <= minimumStock", example = "true")
    private Boolean lowStockOnly;

    @Schema(description = "Filter by active state (true/false)", example = "true")
    private Boolean active;
}
