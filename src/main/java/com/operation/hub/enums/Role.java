package com.operation.hub.enums;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public enum Role {
    ROLE_BASIC(HrType.AUTH.BASIC.getCode(), 1, "BASIC"),
    ROLE_ADVANCED(HrType.AUTH.ADVANCED.getCode(), 2, "ADVANCED"),
    ROLE_ADMIN(HrType.AUTH.ADMIN.getCode(), 9, "ADMIN"),
    ROLE_SUPER_ADMIN("SUPER_ADMIN", 99, "SUPER_ADMIN");

    private final String code;
    private final int intValue;
    private final String roleName;

    Role(String code, int intValue, String roleName) {
        this.code = code;
        this.intValue = intValue;
        this.roleName = roleName;
    }

    public static Role fromCode(String code) {
        for (Role role : Role.values()) {
            if (role.getCode().equals(code)) {
                return role;
            }
        }
        return null;
    }

    public static List<String> getRoleList(String accessLevel) {
        Role role = Role.fromCode(accessLevel);

        if(role == null) return null;

        List<String> roleList = new ArrayList<>();

        for(Role r : Role.values()) {
            if(role.intValue >= r.intValue) {
                roleList.add(r.name());
            }
        }

        return roleList;
    }
}
