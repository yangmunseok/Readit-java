package org.spring.createa.demoproject.user.internal;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

/** 컨트롤러에서 로그인한 사용자를 {@link UserSummary}로 받는다. 로그인하지 않았으면 null이다. 다른 모듈은 {@link org.spring.createa.demoproject.common.LoginUserId}를 쓴다. */
@Documented
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@AuthenticationPrincipal(expression = "#this == 'anonymousUser' ? null : summary")
@interface CurrentUser {

}
