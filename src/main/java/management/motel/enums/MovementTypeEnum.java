package management.motel.enums;

import lombok.Getter;

@Getter
public enum MovementTypeEnum {
    ENTRY("ENTRY"),
    EXIT("EXIT");

    private final String code;

    MovementTypeEnum(String code) {
        this.code = code;
    }
}
