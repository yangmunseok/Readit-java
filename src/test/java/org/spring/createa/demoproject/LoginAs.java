package org.spring.createa.demoproject;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** 모듈 테스트가 {@code user} 모듈 없이 로그인한 요청을 보낼 수 있게 한다. */
public final class LoginAs {

  private LoginAs() {
  }

  public static RequestPostProcessor loginAs(int userId) {
    return authentication(new TestingAuthenticationToken(new Principal(userId), null, "USER"));
  }

  /** {@link LoginUserId}는 principal의 id를 읽는다. */
  public static class Principal {

    private final int id;

    Principal(int id) {
      this.id = id;
    }

    public int getId() {
      return id;
    }
  }
}
