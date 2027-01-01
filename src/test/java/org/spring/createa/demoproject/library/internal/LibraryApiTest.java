package org.spring.createa.demoproject.library.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.spring.createa.demoproject.LoginAs.loginAs;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.spring.createa.demoproject.ModuleTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@ModuleTest
class LibraryApiTest {

  private static final String ISBN = "9788936434267";

  @Autowired
  MockMvcTester mvc;
  @MockitoBean
  LibraryService libraryService;

  @Test
  @DisplayName("소장 도서관을 조회한다")
  void libraries() {
    when(libraryService.findOwnerLibraries(ISBN, "11", "11010")).thenReturn(
        List.of(new Library("도서관", "주소", "02", "https://example.com", "9-18", "월")));

    assertThat(get("/api/books/" + ISBN + "/libraries?region=11&dtlRegion=11010")).hasStatusOk()
        .bodyJson().extractingPath("$[0].libName").isEqualTo("도서관");
  }

  @ParameterizedTest
  @ValueSource(strings = {"abc", "978893643426", "97889364342670", "978893643426X"})
  @DisplayName("ISBN이 숫자 13자리가 아니면 외부 API를 부르지 않고 400을 돌려준다")
  void invalidIsbn(String isbn) {
    assertThat(get("/api/books/" + isbn + "/libraries?region=11&dtlRegion=11010")).hasStatus(400)
        .bodyJson().extractingPath("$.detail").isEqualTo("ISBN은 숫자 13자리여야 합니다.");

    verifyNoInteractions(libraryService);
  }

  private MvcTestResult get(String uri) {
    return mvc.get().uri(uri).with(loginAs(7, "독자")).exchange();
  }
}
