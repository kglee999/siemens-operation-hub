package com.operation.hub.validation;

import jakarta.validation.groups.Default;

/**
 * 검증 그룹: 등록할 때만 검사하는 항목에 붙인다.
 * Default 를 물려받으므로 @Validated(OnCreate.class) 로 검사하면 그룹을 정하지 않은 항목도 함께 검사된다.
 * 예) 모델: @NotBlank(groups = OnCreate.class, message = "Team 을 선택하세요.")
 *     컨트롤러(등록): public ... insert(@Validated(OnCreate.class) @RequestBody HrData param)
 */
public interface OnCreate extends Default {
}
