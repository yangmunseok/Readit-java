package org.spring.createa.demoproject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.catalog.SimilarBookService;
import org.spring.createa.demoproject.catalog.internal.client.data4library.Data4LibraryServiceApi;
import org.spring.createa.demoproject.catalog.internal.client.data4library.SearchDetailResponse;
import org.spring.createa.demoproject.recommendation.internal.ViewedBook;
import org.spring.createa.demoproject.recommendation.internal.ViewedBookRepository;
import org.spring.createa.demoproject.review.internal.Review;
import org.spring.createa.demoproject.review.internal.ReviewRepository;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserPrincipal;
import org.spring.createa.demoproject.user.internal.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("요청 데이터로 로그인한 사용자의 정보를 덮어쓸 수 없다")
public class UserBindingTest {

  private static final int OTHER_ID = 777;
  private static final String ISBN = "9791198363510";

  @Autowired
  MockMvcTester mvc;
  @Autowired
  JsonMapper jsonMapper;
  @Autowired
  JdbcTemplate jdbcTemplate;
  @Autowired
  UserRepository userRepository;
  @Autowired
  ReviewRepository reviewRepository;
  @Autowired
  ViewedBookRepository viewedBookRepository;

  @MockitoBean
  SimilarBookService similarBookService;
  @MockitoBean
  Data4LibraryServiceApi data4LibraryServiceApi;

  User loginUser;
  UserPrincipal principal;
  int userId;
  int reviewId;

  @BeforeEach
  void init() {
    reviewRepository.deleteAll();
    viewedBookRepository.deleteAll();
    userRepository.deleteAll();
    loginUser = userRepository.save(new User("tester@mail.com", "tester", "USER", "local", "pass"));
    userId = loginUser.getId();
    principal = UserPrincipal.builder().user(loginUser).name("tester").build();
    reviewId = reviewRepository.save(new Review(ISBN, "재밌네요", 3, userId, "tester")).getId();
  }

  @Test
  void likeOrUnlikeReview() {
    assertThat(mvc.post().uri("/api/comments/{id}/like", reviewId).param("id", "777")
        .param("role", "ADMIN").with(csrf()).with(user(principal))).hasStatusOk();

    assertThat(jdbcTemplate.queryForList("select liker_id from comments_liker", Integer.class))
        .containsExactly(userId);
    assertUserUnchanged();
  }

  @Test
  void postReview() {
    reviewRepository.deleteAll();

    assertThat(mvc.post().uri("/api/comments").param("id", "777").param("role", "ADMIN")
        .contentType(MediaType.APPLICATION_JSON).content("""
            {"isbn13": "%s", "content": "재밌네요", "score": 3, "id": 777, "role": "ADMIN",
             "userId": 777, "commenterId": 777}""".formatted(ISBN))
        .with(csrf()).with(user(principal))).hasStatus(201);

    assertThat(reviewRepository.findAll()).extracting(Review::getCommenterId)
        .containsExactly(userId);
    assertUserUnchanged();
  }

  @Test
  void patchReview() {
    assertThat(mvc.patch().uri("/api/comments/{id}", reviewId).param("role", "ADMIN")
        .contentType(MediaType.APPLICATION_JSON).content("""
            {"content": "수정", "score": 5, "role": "ADMIN", "userId": 777, "commenterId": 777}""")
        .with(csrf()).with(user(principal))).hasStatusOk();

    Review patched = reviewRepository.findReviewById(reviewId);
    assertThat(patched.getContent()).isEqualTo("수정");
    assertThat(patched.getCommenterId()).isEqualTo(userId);
    assertUserUnchanged();
  }

  @Test
  void deleteReview() {
    int others = reviewRepository.save(new Review(ISBN, "남의 리뷰", 3, OTHER_ID, "남")).getId();

    assertThat(mvc.delete().uri("/api/comments/{id}", others).param("id", "777")
        .param("userId", "777").param("role", "ADMIN").with(csrf()).with(user(principal)))
        .hasStatus(403);

    assertThat(reviewRepository.existsById(others)).isTrue();
    assertUserUnchanged();
  }

  @Test
  void recommendations() {
    ViewedBook viewedBook = new ViewedBook(userId, ISBN);
    viewedBook.setViewedAt(Instant.now());
    viewedBookRepository.save(viewedBook);

    assertThat(mvc.get().uri("/api/recommendations").param("id", "777").param("role", "ADMIN")
        .with(user(principal))).hasStatusOk();

    verify(similarBookService).findSimilarBooks(List.of(ISBN));
    assertUserUnchanged();
  }

  @Test
  void bookDetail() {
    when(data4LibraryServiceApi.getBookByIsbn(any(), any(), any())).thenReturn(jsonMapper.readValue("""
        {"response": {"detail": [{"book": {"bookname": "아몬드", "isbn13": "%s"}}]}}""".formatted(ISBN),
        SearchDetailResponse.class));

    assertThat(mvc.get().uri("/api/books/{isbn}", ISBN).param("id", "777").param("role", "ADMIN")
        .with(user(principal))).hasStatusOk();

    assertThat(viewedBookRepository.findAll()).extracting(ViewedBook::getUserId)
        .containsExactly(userId);
    assertUserUnchanged();
  }

  private void assertUserUnchanged() {
    assertThat(loginUser.getId()).isEqualTo(userId);
    assertThat(loginUser.getRole()).isEqualTo("USER");
  }
}
