package management.motel.enums;

import lombok.Getter;

@Getter
public enum RoleEnum {
    ADMIN("ADMIN"),
    MANAGER("MANAGER"),
    RECEPTIONIST("RECEPTIONIST");

    private final String code;

    RoleEnum(String code) {
        this.code = code;
    }

    public String getRoleName() {
        return "ROLE_" + code;
    }
}
