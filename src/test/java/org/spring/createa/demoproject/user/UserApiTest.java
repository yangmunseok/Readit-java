package org.spring.createa.demoproject.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.ModuleTest;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@ModuleTest
class UserApiTest {

  @Autowired
  MockMvcTester mvc;

  @Test
  @DisplayName("로그인하지 않았으면 내 정보는 204다")
  void anonymousMe() {
    assertThat(mvc.get().uri("/api/me")).hasStatus(204).body().isEmpty();
  }

  @Test
  @DisplayName("내 정보에는 id와 name만 있다")
  void meHidesSensitiveFields() {
    User me = new User("me@mail.com", "나", "USER", "local", "secret-hash");
    me.setId(7);
    UserPrincipal principal = UserPrincipal.builder().user(me).name("나").build();

    assertThat(mvc.get().uri("/api/me").with(user(principal))).hasStatusOk().bodyJson()
        .isStrictlyEqualTo("{\"id\": %d, \"name\": \"나\"}".formatted(7));
  }
}
