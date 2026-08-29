package management.motel.enums;

import lombok.Getter;

@Getter
public enum SuiteTypeEnum {
    STANDARD("STANDARD"),
    LUXURY("LUXURY"),
    PREMIUM("PREMIUM");

    private final String code;

    SuiteTypeEnum(String code) {
        this.code = code;
    }
}
