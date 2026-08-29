package management.motel.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import management.motel.enums.RentalTypeEnum;

@Data
@Schema(description = "Rental check-in request")
public class RentalRequest {

    @NotNull
    @Schema(description = "ID of suite to rent", example = "1")
    private Long suiteId;

    @Schema(description = "Rental stay rate type: HOURLY (default) or OVERNIGHT", example = "HOURLY")
    private RentalTypeEnum rentalType = RentalTypeEnum.HOURLY;
}
