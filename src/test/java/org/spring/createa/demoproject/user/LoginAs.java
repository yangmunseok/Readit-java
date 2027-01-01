package org.spring.createa.demoproject.user;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** 다른 모듈의 테스트가 {@code user.internal}을 쓰지 않고 로그인한 요청을 보낼 수 있게 한다. */
public final class LoginAs {

  private LoginAs() {
  }

  public static RequestPostProcessor loginAs(int id, String name) {
    return authentication(new TestingAuthenticationToken(
        new Principal(new UserSummary(id, name)), null, "USER"));
  }

  /** {@link CurrentUser}는 principal의 summary를 읽는다. */
  public static class Principal {

    private final UserSummary summary;

    Principal(UserSummary summary) {
      this.summary = summary;
    }

    public UserSummary getSummary() {
      return summary;
    }
  }
}
