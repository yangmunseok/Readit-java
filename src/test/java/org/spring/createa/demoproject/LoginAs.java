package org.spring.createa.demoproject;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

import org.spring.createa.demoproject.common.LoginUserId;
import org.spring.createa.demoproject.common.LoginUserName;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** 모듈 테스트가 {@code user} 모듈 없이 로그인한 요청을 보낼 수 있게 한다. */
public final class LoginAs {

  private LoginAs() {
  }

  public static RequestPostProcessor loginAs(int userId, String nickname) {
    return authentication(new TestingAuthenticationToken(new Principal(userId, nickname), null, "USER"));
  }

  /** {@link LoginUserId}와 {@link LoginUserName}이 읽는 값만 담는다. */
  public static class Principal {

    private final int id;
    private final String nickname;

    Principal(int id, String nickname) {
      this.id = id;
      this.nickname = nickname;
    }

    public int getId() {
      return id;
    }

    public String getNickname() {
      return nickname;
    }
  }
}
