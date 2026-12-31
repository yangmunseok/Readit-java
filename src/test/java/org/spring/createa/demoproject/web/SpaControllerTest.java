package org.spring.createa.demoproject.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SpaControllerTest {

  @Autowired
  MockMvcTester mvc;

  @ParameterizedTest
  @ValueSource(strings = {"/", "/books?query=almond", "/books/popular", "/books/9788936434267"})
  @DisplayName("React 화면은 로그인해야 볼 수 있다")
  void servesReactAppAfterLogin(String uri) {
    assertThat(mvc.get().uri(uri).with(user("tester")))
        .hasForwardedUrl("/app/index.html");
    assertThat(mvc.get().uri(uri).accept(MediaType.TEXT_HTML)).hasStatus3xxRedirection();
  }

  @ParameterizedTest
  @ValueSource(strings = {"/login", "/login?error=email_in_use", "/signup"})
  @DisplayName("로그인과 가입 화면은 로그인하지 않아도 볼 수 있다")
  void servesPublicPages(String uri) {
    assertThat(mvc.get().uri(uri).accept(MediaType.TEXT_HTML))
        .hasForwardedUrl("/app/index.html");
  }

  /** 테스트할 때는 빌드한 파일이 없을 수 있으므로, 로그인 화면으로 보내지 않는지만 본다. */
  @ParameterizedTest
  @ValueSource(strings = {"/app/index.html", "/app/assets/index.js"})
  @DisplayName("React 파일은 로그인하지 않아도 받을 수 있다")
  void servesPublicAssets(String uri) {
    assertThat(mvc.get().uri(uri).accept(MediaType.TEXT_HTML).exchange().getResponse().getStatus())
        .isIn(200, 404);
  }
}
