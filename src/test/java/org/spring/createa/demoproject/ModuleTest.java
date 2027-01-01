package org.spring.createa.demoproject;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 테스트가 들어 있는 모듈만 띄운다. 다른 모듈의 빈은 {@code @MockitoBean}으로 대신한다.
 *
 * <p>모듈 밖에 있는 {@link ApiExceptionHandler}와 {@link HttpClientConfig}는 여러 모듈이 쓰므로 함께 띄운다. 보안 설정은 {@code user} 모듈에 있어서,
 * 다른 모듈에서는 Spring Boot의 기본 설정(모든 요청에 로그인 필요)이 적용된다.
 *
 * <p>{@code @ApplicationModuleTest}는 테스트 객체 하나를 클래스 전체가 함께 쓰므로, 필드가 섞이지 않게 JUnit의 기본값으로 되돌린다.
 */
@ApplicationModuleTest
@TestInstance(Lifecycle.PER_METHOD)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({ApiExceptionHandler.class, HttpClientConfig.class})
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ModuleTest {

}
