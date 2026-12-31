package org.spring.createa.demoproject.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import java.util.Map;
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
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class RegisterTest {

  @Autowired
  MockMvcTester mvc;

  @Autowired
  JsonMapper jsonMapper;
  @Autowired
  UserService userService;
  @Autowired
  UserRepository userRepository;
  @Autowired
  CommentRepository commentRepository;
  @Autowired
  PasswordEncoder passwordEncoder;

  @BeforeEach
  void init() {
    commentRepository.deleteAll();
    userRepository.deleteAll();
  }

  @Test
  @DisplayName("가입 요청에 기존 회원의 id를 넣어도 그 회원의 정보는 바뀌지 않는다")
  void cannotOverwriteExistingUser() {
    int victimId = userService.register(
        new User("victim@mail.com", "victim", "USER", "local", "victim-pass")).getId();

    assertThat(signup(new MockHttpSession(), Map.of("id", victimId, "name", "attacker",
        "email", "attacker@mail.com", "password", "attacker-pass"))).hasStatus(204);

    User victim = userRepository.findById(victimId).orElseThrow();
    assertThat(victim.getName()).isEqualTo("victim");
    assertThat(victim.getEmail()).isEqualTo("victim@mail.com");
    assertThat(passwordEncoder.matches("victim-pass", victim.getPassword())).isTrue();

    User attacker = userRepository.findUserByName("attacker");
    assertThat(attacker).isNotNull();
    assertThat(attacker.getId()).isNotEqualTo(victimId);
  }

  @Test
  @DisplayName("role, provider 등은 요청으로 정할 수 없다")
  void ignoresServerManagedFields() {
    assertThat(signup(new MockHttpSession(), Map.of("name", "name", "email", "tester@mail.com",
        "password", "pass", "role", "ADMIN", "provider", "google"))).hasStatus(204);

    User saved = userRepository.findUserByName("name");
    assertThat(saved.getRole()).isEqualTo("USER");
    assertThat(saved.getProvider()).isEqualTo("local");
  }

  @Test
  @DisplayName("가입 후 자동 로그인은 기존 세션이 아닌 새 세션에서 이루어진다")
  void startsNewSessionOnLogin() {
    MockHttpSession oldSession = new MockHttpSession();
    String oldId = oldSession.getId();

    var result = signup(oldSession,
        Map.of("name", "name", "email", "tester@mail.com", "password", "pass"));

    var newSession = result.getRequest().getSession(false);
    assertThat(newSession).isNotNull();
    assertThat(newSession.getAttribute(
        HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY)).isNotNull();
    assertThat(newSession.getId()).isNotEqualTo(oldId);
    assertThat(oldSession.isInvalid()).isTrue();
  }

  @ParameterizedTest
  @CsvSource({
      "'  ', tester@mail.com, pass, 이름을 입력해 주세요.",
      "name, '', pass, 이메일을 입력해 주세요.",
      "name, not-an-email, pass, 이메일 형식이 올바르지 않습니다.",
      "name, tester@mail.com, '', 비밀번호를 입력해 주세요.",
      "name, tester@mail.com, 가나다라마바사아자차카타파하가나다라마바사아자차카, 비밀번호가 너무 깁니다."})
  @DisplayName("잘못된 값이면 가입하지 않고 안내 문구로 답한다")
  void rejectsInvalidInput(String name, String email, String password, String message) {
    assertThat(signup(new MockHttpSession(),
        Map.of("name", name, "email", email, "password", password)))
        .hasStatus(400).bodyJson().extractingPath("$.detail").isEqualTo(message);
    assertThat(userRepository.count()).isZero();
  }

  @Test
  @DisplayName("빠진 값이 있어도 안내 문구로 답한다")
  void rejectsMissingField() {
    assertThat(signup(new MockHttpSession(), Map.of("name", "name", "email", "tester@mail.com")))
        .hasStatus(400).bodyJson().extractingPath("$.detail").isEqualTo("비밀번호를 입력해 주세요.");
  }

  @ParameterizedTest
  @CsvSource({"newname, tester@mail.com, 이미 가입된 이메일입니다.",
      "tester, new@mail.com, 이미 사용된 유저네임입니다."})
  @DisplayName("중복 가입이면 이유를 알려주고, 세션은 그대로 둔다")
  void rejectsDuplicate(String name, String email, String message) {
    userService.register(new User("tester@mail.com", "tester", "USER", "local", "pass"));
    MockHttpSession session = new MockHttpSession();

    assertThat(signup(session, Map.of("name", name, "email", email, "password", "pass")))
        .hasStatus(409).bodyJson().extractingPath("$.detail").isEqualTo(message);
    assertThat(session.isInvalid()).isFalse();
    assertThat(userRepository.count()).isEqualTo(1);
  }

  private MvcTestResult signup(MockHttpSession session, Map<String, Object> body) {
    return mvc.post().uri("/api/signup").with(csrf()).session(session)
        .contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(body))
        .exchange();
  }
}
