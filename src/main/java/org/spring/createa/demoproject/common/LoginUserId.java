package org.spring.createa.demoproject.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

/**
 * 컨트롤러에서 로그인한 사용자의 id를 받는다. 로그인하지 않았으면 null이므로, 로그인 없이 쓸 수 있는 API는 {@code Integer}로,
 * 로그인해야 하는 API는 {@code int}로 받는다.
 */
@Documented
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@AuthenticationPrincipal(expression = "#this == 'anonymousUser' ? null : id")
public @interface LoginUserId {

}
