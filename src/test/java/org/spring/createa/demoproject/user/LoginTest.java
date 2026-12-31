package org.spring.createa.demoproject.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.spring.createa.demoproject.comment.internal.CommentRepository;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserRepository;
import org.spring.createa.demoproject.user.internal.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** 브라우저처럼 로그인하지 않은 세션에서 CSRF 토큰을 받아 요청한다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LoginTest {

  @Autowired
  MockMvcTester mvc;
  @Autowired
  JsonMapper jsonMapper;
  @Autowired
  UserService userService;
  @MockitoSpyBean
  UserRepository userRepository;
  @Autowired
  CommentRepository commentRepository;

  MockHttpSession session = new MockHttpSession();

  @BeforeEach
  void init() {
    commentRepository.deleteAll();
    userRepository.deleteAll();
  }

  @Test
  @DisplayName("로그인하면 세션 id가 바뀌고 내 정보를 볼 수 있다")
  void login() throws Exception {
    userService.register(new User("tester@mail.com", "독자", "USER", "local", "pass"));
    String oldId = session.getId();

    assertThat(postLogin("독자", "pass")).hasStatus(204);

    assertThat(session.getId()).isNotEqualTo(oldId);
    assertThat(mvc.get().uri("/api/me").session(session)).hasStatusOk()
        .bodyJson().extractingPath("$.name").isEqualTo("독자");
  }

  @ParameterizedTest
  @CsvSource({"독자, wrong", "없는사람, pass", "소셜회원, pass", "'', ''"})
  @DisplayName("로그인에 실패하면 이유를 401 본문으로 알려준다")
  void loginFailure(String name, String password) throws Exception {
    userService.register(new User("tester@mail.com", "독자", "USER", "local", "pass"));
    userRepository.save(new User("social@mail.com", "소셜회원", "USER", "kakao", null));

    assertThat(postLogin(name, password)).hasStatus(401).bodyJson()
        .extractingPath("$.detail").isEqualTo("사용자 이름이나 비밀번호가 맞지 않습니다.");
    assertThat(mvc.get().uri("/api/me").session(session)).hasStatus(401);
  }

  @Test
  @DisplayName("서버 문제로 실패하면 비밀번호가 틀렸다고 하지 않는다")
  void serverError() throws Exception {
    doThrow(new DataAccessResourceFailureException("DB")).when(userRepository)
        .findUserByName(any());

    assertThat(postLogin("독자", "pass")).hasStatus(500).body().isEmpty();
  }

  @Test
  @DisplayName("CSRF 토큰이 없으면 로그인할 수 없다")
  void requiresCsrf() {
    assertThat(mvc.post().uri("/api/login").param("username", "독자").param("password", "pass"))
        .hasStatus(403);
  }

  @Test
  @DisplayName("가입하면 바로 로그인된다")
  void signup() throws Exception {
    JsonNode csrf = csrf();
    MvcTestResult result = mvc.post().uri("/api/signup").session(session)
        .header(csrf.get("headerName").asString(), csrf.get("token").asString())
        .contentType(MediaType.APPLICATION_JSON).content("""
            {"name": "독자", "email": "tester@mail.com", "password": "pass"}""").exchange();

    assertThat(result).hasStatus(204);
    var loggedIn = (MockHttpSession) result.getRequest().getSession(false);
    assertThat(mvc.get().uri("/api/me").session(loggedIn)).hasStatusOk();
  }

  private MvcTestResult postLogin(String name, String password) throws Exception {
    JsonNode csrf = csrf();
    return mvc.post().uri("/api/login").session(session)
        .header(csrf.get("headerName").asString(), csrf.get("token").asString())
        .param("username", name).param("password", password).exchange();
  }

  private JsonNode csrf() throws Exception {
    return jsonMapper.readTree(mvc.get().uri("/api/csrf").session(session).exchange()
        .getResponse().getContentAsString());
  }
}
