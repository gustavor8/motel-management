package management.motel.enums;

import lombok.Getter;

@Getter
public enum SuiteStatusEnum {
    AVAILABLE("AVAILABLE"),
    OCCUPIED("OCCUPIED"),
    CLEANING("CLEANING"),
    MAINTENANCE("MAINTENANCE");

    private final String code;

    SuiteStatusEnum(String code) {
        this.code = code;
    }
}
