package org.spring.createa.demoproject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.spring.createa.demoproject.book.BookDTO;
import org.spring.createa.demoproject.book.BookSearchResult;
import org.spring.createa.demoproject.book.ExternalBookService;
import org.spring.createa.demoproject.book.Library;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
public class ControllerRoutingTest {

  private static final String ISBN = "9788936434267";

  @Autowired
  MockMvcTester mvc;

  @MockitoBean
  ExternalBookService externalBookService;

  @ParameterizedTest
  @CsvSource({
      "/, home",
      "/books/9788936434267, getBookByIsbn",
      "/books/popular, getPopularBooks",
      "/books?query=almond, searchBook",
      "/libraries?isbn=9788936434267&region=11&dtlRegion=11010, searchLibraries",
      "/login, login"})
  @DisplayName("각 주소가 맞는 컨트롤러로 연결되어 화면이 나오고, 호출 로그가 남는다")
  void rendersAndLogs(String uri, String method, CapturedOutput output) {
    BookDTO book = new BookDTO(1, "아몬드", "손원평", "창비", null, "2017", ISBN, null, null, null,
        null, "설명", "https://example.com/book.jpg", 1);
    when(externalBookService.getTop100LoanedBooks(any())).thenReturn(Collections.nCopies(6, book));
    when(externalBookService.findBookByIsbn(ISBN)).thenReturn(book);
    when(externalBookService.searchBooks(any(), any(), any()))
        .thenReturn(new BookSearchResult(List.of(book), 1));
    when(externalBookService.findOwnerLibraries(any(), any(), any()))
        .thenReturn(List.of(new Library("도서관", "주소", "02", "https://example.com", "9-18", "월")));
    UserPrincipal principal = UserPrincipal.builder()
        .user(new User("tester@mail.com", "tester", "USER", "local", "pass")).name("tester").build();

    assertThat(mvc.get().uri(uri).with(user(principal))).hasStatusOk();
    assertThat(output).contains(method + " invoked");
  }
}
