package org.spring.createa.demoproject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.spring.createa.demoproject.book.BookDTO;
import org.spring.createa.demoproject.book.BookRecommendationService;
import org.spring.createa.demoproject.book.BookSearchResult;
import org.spring.createa.demoproject.book.BookSearchService;
import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.Library;
import org.spring.createa.demoproject.book.LibraryService;
import org.spring.createa.demoproject.book.PopularBookService;
import org.spring.createa.demoproject.comment.CommentService;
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
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class JsonApiTest {

  private static final String ISBN = "9788936434267";

  @Autowired
  MockMvcTester mvc;
  @Autowired
  JsonMapper jsonMapper;
  @Autowired
  CommentService commentService;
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
  BookSearchService bookSearchService;
  @MockitoBean
  LibraryService libraryService;
  @MockitoBean
  PopularBookService popularBookService;

  User me;
  User other;
  BookDTO book = new BookDTO("아몬드", "손원평", "창비", "2017", ISBN, null, "설명",
        "https://example.com/book.jpg", 1);

  @BeforeEach
  void init() {
    commentRepository.deleteAll();
    viewedBookRepository.deleteAll();
    userRepository.deleteAll();
    me = userRepository.save(new User("me@mail.com", "나", "USER", "local", "secret-hash"));
    other = userRepository.save(new User("other@mail.com", "남", "USER", "local", "secret-hash"));
    when(bookSearchService.findBookByIsbn(ISBN)).thenReturn(book);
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
    when(bookSearchService.searchBooks("a", 1, 20))
        .thenReturn(new BookSearchResult(List.of(book), 1));

    for (String uri : List.of("/api/books?query=a", "/api/books/popular", "/api/books/categories",
        "/api/books/" + ISBN, "/api/books/" + ISBN + "/libraries?region=11&dtlRegion=11010")) {
      assertThat(mvc.get().uri(uri)).as(uri).hasStatusOk();
    }
    assertThat(viewedBookRepository.count()).isZero();
  }

  @Test
  @DisplayName("로그인하지 않아도 리뷰를 읽을 수 있고, 내 리뷰나 좋아요로 표시되지 않는다")
  void anonymousComments() {
    int id = commentService.addComment(ISBN, "재밌네요", 5, me.getId()).id();
    commentService.likeOrUnlikeComment(id, me.getId());

    assertThat(mvc.get().uri("/api/comments?isbn13=" + ISBN)).hasStatusOk().bodyJson()
        .extractingPath("$[0]").asMap().containsEntry("commenterName", "나")
        .containsEntry("likes", 1).containsEntry("mine", false).containsEntry("liked", false);
  }

  @Test
  @DisplayName("로그인하지 않았으면 내 정보는 204다")
  void anonymousMe() {
    assertThat(mvc.get().uri("/api/me")).hasStatus(204).body().isEmpty();
  }

  @Test
  @DisplayName("내 정보에는 id와 name만 있다")
  void meHidesSensitiveFields() {
    assertThat(get("/api/me")).hasStatusOk().bodyJson()
        .isStrictlyEqualTo("{\"id\": %d, \"name\": \"나\"}".formatted(me.getId()));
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
  @DisplayName("도서 검색 결과와 전체 페이지 수를 돌려준다")
  void search() {
    when(bookSearchService.searchBooks("아몬드", 2, 10))
        .thenReturn(new BookSearchResult(List.of(book), 3));

    assertThat(get("/api/books?query=아몬드&page=2&size=10")).hasStatusOk().bodyJson()
        .isStrictlyEqualTo("""
            {"totalPages": 3, "books": [{"isbn13": "9788936434267", "title": "아몬드", "subtitle": null,
              "author": "손원평", "publisher": "창비", "publicationYear": "2017",
              "description": "설명", "imageUrl": "https://example.com/book.jpg", "ranking": 1}]}
            """);
  }

  @ParameterizedTest
  @ValueSource(strings = {"/api/books", "/api/books?query= ", "/api/books?query=a&page=0",
      "/api/books?query=a&page=51", "/api/books?query=a&size=51", "/api/books/popular?category=X"})
  @DisplayName("잘못된 요청 값은 400이다")
  void badRequest(String uri) {
    assertThat(get(uri)).hasStatus(400).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
  }

  @Test
  @DisplayName("분야 코드로 인기 도서를 조회한다")
  void popular() {
    when(popularBookService.getPopularBooks(Category.LITERATURE)).thenReturn(List.of(book));

    assertThat(get("/api/books/categories")).bodyJson()
        .extractingPath("$[?(@.code=='LITERATURE')].name").asArray().containsExactly("문학");
    assertThat(get("/api/books/popular?category=LITERATURE")).hasStatusOk().bodyJson()
        .extractingPath("$[0].title").isEqualTo("아몬드");
  }

  @Test
  @DisplayName("소장 도서관을 조회한다")
  void libraries() {
    when(libraryService.findOwnerLibraries(ISBN, "11", "11010")).thenReturn(
        List.of(new Library("도서관", "주소", "02", "https://example.com", "9-18", "월")));

    assertThat(get("/api/books/" + ISBN + "/libraries?region=11&dtlRegion=11010")).hasStatusOk()
        .bodyJson().extractingPath("$[0].libName").isEqualTo("도서관");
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

  @Test
  @DisplayName("없는 책은 404, 외부 API 장애는 502이고 기록되지 않는다")
  void detailFailures() {
    when(bookSearchService.findBookByIsbn("9780000000000")).thenThrow(new NoSuchElementException());
    when(bookSearchService.findBookByIsbn("9780000000001")).thenThrow(new RestClientException("down"));

    assertThat(get("/api/books/9780000000000")).hasStatus(404);
    assertThat(get("/api/books/9780000000001")).hasStatus(502);
    assertThat(viewHistoryService.findRecentIsbns(me.getId())).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"abc", "978893643426", "97889364342670", "978893643426X"})
  @DisplayName("ISBN이 숫자 13자리가 아니면 외부 API를 부르지 않고 400을 돌려준다")
  void invalidIsbn(String isbn) {
    String message = "ISBN은 숫자 13자리여야 합니다.";

    for (String uri : List.of("/api/books/" + isbn, "/api/comments?isbn13=" + isbn,
        "/api/books/" + isbn + "/libraries?region=11&dtlRegion=11010")) {
      assertThat(get(uri)).hasStatus(400).bodyJson().extractingPath("$.detail").isEqualTo(message);
    }
    assertThat(send(HttpMethod.POST, "/api/comments", comment("재밌네요", 3).replace(ISBN, isbn)))
        .hasStatus(400).bodyJson().extractingPath("$.detail").isEqualTo(message);

    verify(bookSearchService, never()).findBookByIsbn(any());
    verify(libraryService, never()).findOwnerLibraries(any(), any(), any());
  }

  @Test
  @DisplayName("리뷰를 쓰고, 고치고, 좋아요를 누르고, 지울 수 있다")
  void commentLifecycle() {
    assertThat(send(HttpMethod.POST, "/api/comments", comment("재밌네요", 4))).hasStatus(201);
    assertThat(get("/api/comments?isbn13=" + ISBN)).bodyJson()
        .extractingPath("$[0]").asMap().containsEntry("commenterName", "나")
        .containsEntry("content", "재밌네요").containsEntry("mine", true)
        .containsEntry("liked", false).doesNotContainKeys("commenter", "commenterId", "likerIds");
    int id = commentService.findCommentsByIsbn13(ISBN, me.getId()).getFirst().id();

    assertThat(send(HttpMethod.PATCH, "/api/comments/" + id, "{\"score\": 5}")).hasStatusOk()
        .bodyJson().extractingPath("$").asMap()
        .containsEntry("score", 5).containsEntry("content", "재밌네요");
    assertThat(send(HttpMethod.POST, "/api/comments/" + id + "/like", "")).hasStatusOk()
        .bodyJson().extractingPath("$").asMap()
        .containsEntry("likes", 1).containsEntry("liked", true);
    assertThat(send(HttpMethod.DELETE, "/api/comments/" + id, "")).hasStatus(204);
    assertThat(commentService.findCommentsByIsbn13(ISBN, me.getId())).isEmpty();
  }

  @Test
  @DisplayName("좋아요 표시는 누른 사람에게만 보이고, 다시 누르면 취소된다")
  void likeToggle() {
    int id = commentService.addComment(ISBN, "남의 리뷰", 3, other.getId()).id();
    String like = "/api/comments/" + id + "/like";

    assertThat(send(HttpMethod.POST, like, "")).bodyJson().extractingPath("$").asMap()
        .containsEntry("liked", true).containsEntry("likes", 1).containsEntry("mine", false);
    assertThat(commentService.findCommentById(id, other.getId()).liked()).isFalse();
    assertThat(send(HttpMethod.POST, like, "")).bodyJson().extractingPath("$").asMap()
        .containsEntry("liked", false).containsEntry("likes", 0);
  }

  @Test
  @DisplayName("남의 리뷰는 고치거나 지울 수 없고, 없는 리뷰는 404다")
  void commentErrors() {
    int id = commentService.addComment(ISBN, "남의 리뷰", 3, other.getId()).id();

    assertThat(send(HttpMethod.PATCH, "/api/comments/" + id, "{\"score\": 1}")).hasStatus(403);
    assertThat(send(HttpMethod.DELETE, "/api/comments/" + id, "")).hasStatus(403).bodyJson()
        .extractingPath("$.detail").isEqualTo("다른 사람의 댓글을 삭제할 수 없습니다.");
    assertThat(send(HttpMethod.DELETE, "/api/comments/0", "")).hasStatus(404);
    assertThat(send(HttpMethod.POST, "/api/comments/0/like", "")).hasStatus(404);
    assertThat(commentService.findCommentById(id, me.getId()).score()).isEqualTo(3);
  }

  @ParameterizedTest
  @CsvSource({"' ', 3, 내용을 입력해 주세요.", "좋아요, 6, 별점은 최대 5점이어야 합니다.",
      "좋아요, , 별점을 선택해 주세요."})
  @DisplayName("리뷰 입력값이 잘못되면 이유를 알려준다")
  void invalidComment(String content, Integer score, String message) {
    assertThat(send(HttpMethod.POST, "/api/comments", comment(content, score))).hasStatus(400)
        .bodyJson().extractingPath("$.detail").isEqualTo(message);
  }

  @Test
  @DisplayName("DB에 담을 수 없는 긴 리뷰는 400이다")
  void tooLongComment() {
    assertThat(send(HttpMethod.POST, "/api/comments", comment("a".repeat(256), 3))).hasStatus(400);
  }

  private MvcTestResult get(String uri) {
    return mvc.get().uri(uri).with(user(principal(me))).exchange();
  }

  private MvcTestResult send(HttpMethod method, String uri, String body) {
    return mvc.method(method).uri(uri).with(csrf()).with(user(principal(me)))
        .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
  }

  private String comment(String content, Integer score) {
    return "{\"isbn13\": \"%s\", \"content\": \"%s\", \"score\": %s}"
        .formatted(ISBN, content, score);
  }

  private UserPrincipal principal(User user) {
    return UserPrincipal.builder().user(user).name(user.getName()).build();
  }
}
