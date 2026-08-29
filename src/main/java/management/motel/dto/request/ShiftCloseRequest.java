package management.motel.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Shift closing request with cash register balance reconciliation")
public class ShiftCloseRequest {

    @NotNull
    @PositiveOrZero
    @Schema(description = "Physical cash/card balance declared by employee at shift end in BRL", example = "1250.00")
    private BigDecimal declaredBalance;

    @Size(max = 500)
    @Schema(description = "Shift closing notes or cash discrepancy explanations", example = "Reconciliation match, all cash counted.")
    private String notes;
}
