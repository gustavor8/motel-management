package management.motel.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import management.motel.enums.RentalTypeEnum;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Financial revenue breakdown by rental modality (HOURLY, OVERNIGHT)")
public class RentalTypeFinancialResponse {

    @Schema(description = "Rental type modality", example = "HOURLY")
    private RentalTypeEnum rentalType;

    @Schema(description = "Number of rentals for this type", example = "15")
    private Long rentalsCount;

    @Schema(description = "Total revenue earned for this rental type", example = "2250.00")
    private BigDecimal totalRevenue;
}
