package com.operation.hub.validation;

import jakarta.validation.groups.Default;

/**
 * 검증 그룹: 수정할 때만 검사하는 항목에 붙인다.
 * Default 를 물려받으므로 @Validated(OnUpdate.class) 로 검사하면 그룹을 정하지 않은 항목도 함께 검사된다.
 * 예) 모델: @NotNull(groups = OnUpdate.class)
 *     컨트롤러(수정): public ... update(@Validated(OnUpdate.class) @RequestBody HrData param)
 */
public interface OnUpdate extends Default {
}
