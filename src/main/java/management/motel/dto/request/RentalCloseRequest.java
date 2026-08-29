package management.motel.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request body for closing rental with optional discount")
public class RentalCloseRequest {

    @DecimalMin(value = "0.00", message = "Discount amount cannot be negative")
    @Schema(description = "Discount amount in BRL to apply to total value", example = "20.00")
    private BigDecimal discountAmount;
}
