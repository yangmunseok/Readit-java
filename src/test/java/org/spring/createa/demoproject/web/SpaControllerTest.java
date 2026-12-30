package org.spring.createa.demoproject.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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

  @Test
  @DisplayName("React 화면은 로그인해야 볼 수 있다")
  void servesReactAppAfterLogin() {
    assertThat(mvc.get().uri("/books/9788936434267").with(user("tester")))
        .hasForwardedUrl("/app/index.html");
    assertThat(mvc.get().uri("/books/9788936434267").accept(MediaType.TEXT_HTML)).hasStatus3xxRedirection();
  }
}
