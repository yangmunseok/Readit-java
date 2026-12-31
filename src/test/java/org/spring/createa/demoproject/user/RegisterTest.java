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
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class RegisterTest {

  @Autowired
  MockMvcTester mvc;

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

    mvc.post().uri("/register").with(csrf())
        .param("id", String.valueOf(victimId))
        .param("name", "attacker")
        .param("email", "attacker@mail.com")
        .param("password", "attacker-pass").exchange();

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
    mvc.post().uri("/register").with(csrf())
        .param("name", "name")
        .param("email", "tester@mail.com")
        .param("password", "pass")
        .param("role", "ADMIN")
        .param("provider", "google").exchange();

    User saved = userRepository.findUserByName("name");
    assertThat(saved.getRole()).isEqualTo("USER");
    assertThat(saved.getProvider()).isEqualTo("local");
  }

  @Test
  @DisplayName("가입 후 자동 로그인은 기존 세션이 아닌 새 세션에서 이루어진다")
  void startsNewSessionOnLogin() {
    MockHttpSession oldSession = new MockHttpSession();
    String oldId = oldSession.getId();

    var result = mvc.post().uri("/register").with(csrf()).session(oldSession)
        .param("name", "name")
        .param("email", "tester@mail.com")
        .param("password", "pass").exchange();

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
  @DisplayName("잘못된 값이면 가입하지 않고 안내 문구를 보여준다")
  void rejectsInvalidInput(String name, String email, String password, String message) {
    var result = mvc.post().uri("/register").with(csrf())
        .param("name", name).param("email", email).param("password", password).exchange();

    assertThat(result).redirectedUrl().isEqualTo("/signup");
    assertThat(result.getMvcResult().getFlashMap().get("message")).isEqualTo(message);
    assertThat(userRepository.count()).isZero();
  }

  @Test
  @DisplayName("중복 가입이면 입력값과 안내 문구를 가지고 가입 화면으로 돌아간다")
  void duplicateKeepsFormValues() {
    userService.register(new User("tester@mail.com", "tester", "USER", "local", "pass"));

    var result = mvc.post().uri("/register").with(csrf())
        .param("name", "newname")
        .param("email", "tester@mail.com")
        .param("password", "pass").exchange();

    assertThat(result).redirectedUrl().isEqualTo("/signup");
    Map<String, Object> flash = result.getMvcResult().getFlashMap();
    assertThat(flash)
        .containsEntry("message", "이미 가입된 이메일입니다.")
        .containsEntry("name", "newname")
        .containsEntry("email", "tester@mail.com");
  }
}
