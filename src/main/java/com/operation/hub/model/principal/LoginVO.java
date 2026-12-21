package com.operation.hub.model.principal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.operation.hub.enums.HrType;
import com.operation.hub.enums.Role;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@ToString
public class LoginVO implements UserDetails {

    private static final long serialVersionUID = 1L;
    // siemens_hr_data 한 행 (비밀번호, 등록 / 수정 정보는 제외). 타입은 HrData 와 같다
    private Long idx;
    // 사번 (Personnel No, 로그인 ID)
    private String pernr;
    private String gid;
    // 이름 영문
    private String name;
    // 이름 한글명
    private String korName;
    // 공통 코드 COMPANY
    private String company;
    private String team;
    private String region;
    private String subRegion;
    private String mainModality;
    private String subModality;
    // 공통 코드 ROLE
    private String role;
    private String mobile;
    private String email;
    // 매니저 (siemens_hr_data idx)
    private Long manager;
    // 접근 권한 (공통 코드 AUTH: BAS / ADV / ADM)
    private String accessLevel;
    // 724 standby (0: off, 1: on)
    private Integer standbyYn;
    // standby off 시작 / 종료 날짜 (yyyyMMdd)
    private String standbyOffStartDt;
    private String standbyOffEndDt;
    // 0: Hold, 1: on
    private Integer status;
    // 운행기록부 관리자 여부 (0: N, 1: Y)
    private Integer carAdminYn;
    // 최종 로그인 일시 (이번 로그인 직전 값)
    private LocalDateTime lastLoginDt;

    // 권한 이름 목록. access_level 이 없거나 모르는 코드면 Basic 으로 본다 (로그인한 사용자는 기본이 Basic).
    // 운행기록부 관리자(car_admin_yn = 1)는 등급과 따로 ROLE_SERVICE_CAR_ADMIN 을 더한다
    public List<String> getRoles() {
        List<String> gradeRoles = Role.getRoleList(accessLevel);
        List<String> roles = gradeRoles == null ? new ArrayList<>(List.of(Role.ROLE_BASIC.name())) : new ArrayList<>(gradeRoles);

        if (Integer.valueOf(1).equals(carAdminYn)) roles.add(Role.ROLE_SERVICE_CAR_ADMIN.name());
        return roles;
    }

    public boolean isAdvanced() {
        return getRoles().contains(Role.ROLE_ADVANCED.name());
    }

    public boolean isAdmin() {
        return getRoles().contains(Role.ROLE_ADMIN.name());
    }

    // 운행기록부 관리자 (차량관리, 운행기록통계). Admin 등급과는 따로다 (CS Webtool 과 같음)
    public boolean isCarAdmin() {
        return getRoles().contains(Role.ROLE_SERVICE_CAR_ADMIN.name());
    }

    // 724 당직관리 (Modality / Region) 를 쓸 수 있는지. Advanced 이상은 모두, Basic 은 자기 Main Modality / Region 의 당직관리만 (CT-SG 는 SG-CT 소속만)
    public boolean canManageDuty(String modality, String region) {
        if (isAdvanced()) return true;

        HrType.MODALITY dutyModality = HrType.MODALITY.of(modality);
        HrType.REGION dutyRegion = HrType.REGION.of(region);
        return dutyModality != null && dutyRegion != null
                && dutyModality == HrType.MODALITY.of(mainModality)
                && dutyRegion == HrType.REGION.of(this.region);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String role : getRoles()) {
            authorities.add(new SimpleGrantedAuthority(role));
        }
        return authorities;
    }

    // 사용자별 비밀번호는 쓰지 않는다 (local 테스트 로그인은 설정의 테스트 비밀번호, SiemensAuthenticationProvider)
    @Override
    @JsonIgnore
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return pernr;
    }

    // 동시 세션 수 제한(SessionRegistry)은 principal 을 equals / hashCode 로 비교해 같은 사용자를 찾는다.
    // 없으면 로그인할 때마다 다른 사용자로 보여 maximumSessions / maxSessionsPreventsLogin 이 동작하지 않는다
    @Override
    public boolean equals(Object o) {
        return o instanceof LoginVO other && Objects.equals(pernr, other.pernr);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(pernr);
    }
}
