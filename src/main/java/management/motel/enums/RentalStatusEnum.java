package management.motel.enums;

import lombok.Getter;

@Getter
public enum RentalStatusEnum {
    IN_PROGRESS("IN_PROGRESS"),
    FINISHED("FINISHED"),
    CANCELLED("CANCELLED");

    private final String code;

    RentalStatusEnum(String code) {
        this.code = code;
    }
}
