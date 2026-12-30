package org.spring.createa.demoproject.user;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserPrincipal;

class UserPrincipalTest {

  @Test
  @DisplayName("Spring Security가 로그에 남기는 principal 문자열에 비밀번호 해시와 이메일이 없다")
  void toStringHidesSensitiveFields() {
    User user = new User("tester@mail.com", "tester", "USER", "local", "$2a$05$hash");
    UserPrincipal principal = UserPrincipal.builder().user(user).name("tester").build();

    assertThat(principal.toString()).contains("tester")
        .doesNotContain("$2a$05$hash")
        .doesNotContain("tester@mail.com");
  }
}
