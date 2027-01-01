package org.spring.createa.demoproject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.BookRecommendationService;
import org.spring.createa.demoproject.book.internal.client.data4library.Data4LibraryServiceApi;
import org.spring.createa.demoproject.book.internal.client.data4library.SearchDetailResponse;
import org.spring.createa.demoproject.book.internal.client.data4library.SearchLibrariesResponse;
import org.spring.createa.demoproject.book.internal.client.kakao.KakaoBookSearchApi;
import org.spring.createa.demoproject.book.internal.client.kakao.KakaoSearchBookResponse;
import org.spring.createa.demoproject.comment.internal.Comment;
import org.spring.createa.demoproject.comment.internal.CommentRepository;
import org.spring.createa.demoproject.history.ViewHistoryService;
import org.spring.createa.demoproject.history.internal.ViewedBookRepository;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserPrincipal;
import org.spring.createa.demoproject.user.internal.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import tools.jackson.databind.json.JsonMapper;

/** 모듈을 모두 띄워, 여러 모듈이 함께 만드는 동작과 접근 권한을 확인한다. 한 모듈의 동작은 그 모듈의 테스트에서 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AppIntegrationTest {

  private static final String ISBN = "9788936434267";

  @Autowired
  MockMvcTester mvc;
  @Autowired
  JsonMapper jsonMapper;
  @Autowired
  ViewHistoryService viewHistoryService;
  @Autowired
  CommentRepository commentRepository;
  @Autowired
  ViewedBookRepository viewedBookRepository;
  @Autowired
  UserRepository userRepository;
  @MockitoBean
  BookRecommendationService bookRecommendationService;
  @MockitoBean
  KakaoBookSearchApi kakaoBookSearchApi;
  @MockitoBean
  Data4LibraryServiceApi data4LibraryServiceApi;

  User me;
  Book book = new Book(ISBN, "아몬드", null, "손원평", "창비", "2017", "설명",
        "https://example.com/book.jpg", 1);

  @BeforeEach
  void init() {
    commentRepository.deleteAll();
    viewedBookRepository.deleteAll();
    userRepository.deleteAll();
    me = userRepository.save(new User("me@mail.com", "나", "USER", "local", "secret-hash"));
    when(data4LibraryServiceApi.getBookByIsbn(eq(ISBN), any(), any())).thenReturn(jsonMapper.readValue("""
        {"response": {"detail": [{"book": {"bookname": "아몬드", "isbn13": "%s"}}]}}""".formatted(ISBN),
        SearchDetailResponse.class));
  }

  @ParameterizedTest
  @CsvSource({"GET, /api/recommendations", "GET, /api/none", "POST, /api/comments",
      "PATCH, /api/comments/1", "DELETE, /api/comments/1", "POST, /api/comments/1/like"})
  @DisplayName("추천과 리뷰 쓰기는 로그인해야 하고, 로그인 화면으로 보내는 대신 본문 없는 401로 답한다")
  void unauthorized(String method, String uri) {
    assertThat(mvc.method(HttpMethod.valueOf(method)).uri(uri).with(csrf())
        .accept(MediaType.TEXT_HTML).contentType(MediaType.APPLICATION_JSON)
        .content(comment("재밌네요", 5))).hasStatus(401).body().isEmpty();
    assertThat(commentRepository.count()).isZero();
  }

  @Test
  @DisplayName("로그인하지 않아도 책을 찾아볼 수 있고, 조회 기록은 남지 않는다")
  void anonymousBooks() {
    when(kakaoBookSearchApi.searchBook(any(), any(), any(), any())).thenReturn(jsonMapper.readValue(
        "{\"meta\": {\"pageable_count\": 0}, \"documents\": []}", KakaoSearchBookResponse.class));
    when(data4LibraryServiceApi.searchLibraries(any(), any(), any(), any(), any())).thenReturn(
        jsonMapper.readValue("{\"response\": {\"libs\": []}}", SearchLibrariesResponse.class));

    for (String uri : List.of("/api/books?query=a", "/api/books/popular", "/api/books/categories",
        "/api/books/" + ISBN, "/api/books/" + ISBN + "/libraries?region=11&dtlRegion=11010")) {
      assertThat(mvc.get().uri(uri)).as(uri).hasStatusOk();
    }
    assertThat(viewedBookRepository.count()).isZero();
  }

  @Test
  @DisplayName("로그인하지 않아도 리뷰를 읽을 수 있고, 내 리뷰나 좋아요로 표시되지 않는다")
  void anonymousComments() {
    Comment written = new Comment(ISBN, "재밌네요", 5, me.getId(), "나");
    written.setLikes(1);
    written.getLikerIds().add(me.getId());
    commentRepository.save(written);

    assertThat(mvc.get().uri("/api/comments?isbn13=" + ISBN)).hasStatusOk().bodyJson()
        .extractingPath("$[0]").asMap().containsEntry("commenterName", "나")
        .containsEntry("likes", 1).containsEntry("mine", false).containsEntry("liked", false);
  }

  @Test
  @DisplayName("소셜 로그인 사용자의 리뷰에는 계정 번호가 아니라 닉네임이 나온다")
  void showsNicknameOfSocialUser() {
    UserPrincipal social = UserPrincipal.builder().user(me).name("1234567890").build();

    assertThat(mvc.post().uri("/api/comments").with(csrf()).with(user(social))
        .contentType(MediaType.APPLICATION_JSON).content(comment("재밌네요", 5))).hasStatus(201)
        .bodyJson().extractingPath("$.commenterName").isEqualTo("나");
  }

  @Test
  @DisplayName("/api/csrf의 토큰으로 데이터를 바꿀 수 있고, 토큰이 없으면 403이다")
  void csrfToken() throws Exception {
    MockHttpSession session = new MockHttpSession();
    var csrf = jsonMapper.readTree(mvc.get().uri("/api/csrf").session(session).with(user(principal(me)))
        .exchange().getResponse().getContentAsString());
    String body = comment("재밌네요", 5);

    assertThat(mvc.post().uri("/api/comments").session(session).with(user(principal(me)))
        .contentType(MediaType.APPLICATION_JSON).content(body)).hasStatus(403);
    assertThat(mvc.post().uri("/api/comments").session(session).with(user(principal(me)))
        .header(csrf.get("headerName").asString(), csrf.get("token").asString())
        .contentType(MediaType.APPLICATION_JSON).content(body)).hasStatus(201);
  }

  @Test
  @DisplayName("책을 조회하면 기록되고 추천에 쓰인다")
  void detailAndRecommendations() {
    when(bookRecommendationService.recommendBooks(List.of(ISBN))).thenReturn(List.of(book));

    assertThat(get("/api/books/" + ISBN)).hasStatusOk().bodyJson()
        .extractingPath("$.title").isEqualTo("아몬드");
    assertThat(viewHistoryService.findRecentIsbns(me.getId())).containsExactly(ISBN);
    assertThat(get("/api/recommendations")).hasStatusOk().bodyJson()
        .extractingPath("$[0].isbn13").isEqualTo(ISBN);
  }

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

  private MvcTestResult get(String uri) {
    return mvc.get().uri(uri).with(user(principal(me))).exchange();
  }

  private String comment(String content, Integer score) {
    return "{\"isbn13\": \"%s\", \"content\": \"%s\", \"score\": %s}"
        .formatted(ISBN, content, score);
  }

  private UserPrincipal principal(User user) {
    return UserPrincipal.builder().user(user).name(user.getName()).build();
  }
}
