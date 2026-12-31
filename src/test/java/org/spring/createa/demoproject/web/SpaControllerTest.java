package org.spring.createa.demoproject.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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
  @ValueSource(strings = {"/", "/books?query=almond", "/books/popular", "/books/9788936434267",
      "/login", "/login?error=email_in_use", "/login/success", "/signup"})
  @DisplayName("화면은 로그인하지 않아도 볼 수 있다")
  void servesReactApp(String uri) {
    assertThat(mvc.get().uri(uri).accept(MediaType.TEXT_HTML))
        .hasForwardedUrl("/app/index.html");
  }

  @Test
  @DisplayName("React 파일은 로그인하지 않아도 받을 수 있다")
  void servesPublicAssets() {
    assertThat(mvc.get().uri("/app/index.html")).hasStatusOk();
  }
}
