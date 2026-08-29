package management.motel.enums;

import lombok.Getter;

@Getter
public enum RentalTypeEnum {
    HOURLY("HOURLY"),
    OVERNIGHT("OVERNIGHT");

    private final String code;

    RentalTypeEnum(String code) {
        this.code = code;
    }
}
