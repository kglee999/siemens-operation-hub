package com.operation.hub.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * XSS 입력 필터가 바꾼 값(D&amp;amp;A)을 원래 글자(D&amp;A)로 되돌려 받는 검색 조건 필드 (String).
 * DB 에 원래 글자로 저장된 컬럼(main_modality, 장비 값)과 비교하는 필드에만 붙인다.
 * 화면에서 입력해 이스케이프된 채로 저장된 컬럼(이름 등)의 검색 조건에 붙이면 검색되지 않는다.
 * 쿼리 / 폼 파라미터를 객체로 받을 때만 동작하고, JSON 본문(@RequestBody)에는 적용되지 않는다. 빈 값은 null 이 된다.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface XssUnescape {
}
