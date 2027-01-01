package org.spring.createa.demoproject.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

/**
 * 컨트롤러에서 로그인한 사용자의 닉네임을 받는다. 소셜 로그인의 {@code Principal.getName()}은 닉네임이 아니라 구글이나 카카오의 계정 번호이므로
 * 대신 쓰면 안 된다.
 */
@Documented
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@AuthenticationPrincipal(expression = "#this == 'anonymousUser' ? null : nickname")
public @interface LoginUserName {

}
