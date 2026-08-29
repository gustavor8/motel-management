package management.motel.enums;

import lombok.Getter;

@Getter
public enum ShiftStatusEnum {
    OPEN("OPEN"),
    CLOSED("CLOSED");

    private final String code;

    ShiftStatusEnum(String code) {
        this.code = code;
    }
}
