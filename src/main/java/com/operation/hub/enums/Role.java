package com.operation.hub.enums;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

// 권한. 등급(access_level)은 intValue 이하의 권한을 모두 갖는다 (CS Webtool Role 과 같은 값).
// ROLE_SERVICE_CAR_ADMIN(99)은 어떤 등급보다 커서 등급으로는 들어가지 않고, car_admin_yn = 1 일 때만 LoginVO.getRoles() 가 더한다
@Getter
public enum Role {
    ROLE_BASIC(HrType.AUTH.BASIC.getCode(), 1, "BASIC"),
    ROLE_ADVANCED(HrType.AUTH.ADVANCED.getCode(), 2, "ADVANCED"),
    ROLE_ADMIN(HrType.AUTH.ADMIN.getCode(), 9, "ADMIN"),
    ROLE_SUPER_ADMIN("SUPER_ADMIN", 10, "SUPER_ADMIN"),
    // 운행기록부 관리자: 차량관리, 운행기록통계
    ROLE_SERVICE_CAR_ADMIN("SERVICE_CAR_ADMIN", 99, "SERVICE_CAR_ADMIN");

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
