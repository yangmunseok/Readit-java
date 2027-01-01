package org.spring.createa.demoproject.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.spring.createa.demoproject.ModuleTest;
import org.spring.createa.demoproject.book.BookRecommendationService;
import org.spring.createa.demoproject.book.BookSearchService;
import org.spring.createa.demoproject.history.ViewHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** 주소 연결만 확인한다. 로그인 없이 열리는지는 보안 설정이 함께 뜨는 AppIntegrationTest에서 확인한다. */
@ModuleTest
@AutoConfigureMockMvc(addFilters = false)
@MockitoBean(types = {BookSearchService.class, BookRecommendationService.class,
    ViewHistoryService.class})
class SpaControllerTest {

  @Autowired
  MockMvcTester mvc;

  @ParameterizedTest
  @ValueSource(strings = {"/", "/books?query=almond", "/books/popular", "/books/9788936434267",
      "/login", "/login?error=email_in_use", "/login/success", "/signup"})
  @DisplayName("화면 주소를 React 앱으로 보낸다")
  void servesReactApp(String uri) {
    assertThat(mvc.get().uri(uri)).hasForwardedUrl("/app/index.html");
  }
}
