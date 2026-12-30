package org.spring.createa.demoproject.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.spring.createa.demoproject.comment.CommentService;
import org.spring.createa.demoproject.comment.CommentView;
import org.spring.createa.demoproject.comment.internal.CommentRepository;
import org.spring.createa.demoproject.user.internal.CustomOidcUserService;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserPrincipal;
import org.spring.createa.demoproject.user.internal.UserRepository;
import org.spring.createa.demoproject.user.internal.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AccessToken.TokenType;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SocialLoginTest {

  static final String ISBN = "9791198363510";

  @Autowired
  CustomOidcUserService oidcUserService;
  @Autowired
  UserService userService;
  @Autowired
  UserRepository userRepository;
  @Autowired
  CommentService commentService;
  @Autowired
  CommentRepository commentRepository;
  @Autowired
  MockMvcTester mvc;

  @BeforeEach
  void init() {
    commentRepository.deleteAll();
    userRepository.deleteAll();
  }

  @Test
  @DisplayName("닉네임을 받지 못하면 임시 이름으로 가입하고, 리뷰 목록도 정상적으로 열린다")
  void registersWithTemporaryName() {
    UserSummary user = login("1", "reader@mail.com", null);

    assertThat(user.name()).matches("독자\\d{4,}");
    commentService.addComment(ISBN, "재밌네요", 5, user.id());
    assertThat(commentService.findCommentsByIsbn13(ISBN, user.id()))
        .extracting(CommentView::commenterName).containsExactly(user.name());
  }

  @Test
  @DisplayName("이름 없이 저장된 기존 회원이 쓴 리뷰도 보여준다")
  void showsReviewsOfNamelessUser() {
    User nameless = userRepository.save(
        new User("old@mail.com", null, "USER", "kakao", null));
    commentService.addComment(ISBN, "재밌네요", 5, nameless.getId());

    assertThat(commentService.findCommentsByIsbn13(ISBN, nameless.getId()))
        .extracting(CommentView::commenterName).containsExactly("알 수 없음");
  }

  @Test
  @DisplayName("이름 없이 저장된 기존 회원은 다시 로그인할 때 임시 이름을 받는다")
  void namesExistingNamelessUser() {
    User nameless = userRepository.save(
        new User("old@mail.com", null, "USER", "kakao", null));

    UserSummary user = login("1", "old@mail.com", null);

    assertThat(user.id()).isEqualTo(nameless.getId());
    assertThat(user.name()).matches("독자\\d{4,}");
    assertThat(userRepository.findUserByName(user.name())).isNotNull();
  }

  @Test
  @DisplayName("이미 있는 이름이면 뒤에 숫자를 붙여 가입한다")
  void addsNumberToTakenName() {
    userService.register(new User("first@mail.com", "홍길동", "USER", "local", "pass"));

    assertThat(login("1", "second@mail.com", "홍길동").name()).matches("홍길동\\d{4,}");
  }

  @Test
  @DisplayName("다시 로그인해도 같은 계정과 이름을 쓴다")
  void reusesAccount() {
    assertThat(login("1", "reader@mail.com", "홍길동"))
        .isEqualTo(login("1", "reader@mail.com", "홍길동"));
    assertThat(userRepository.count()).isEqualTo(1);
  }

  @Test
  @DisplayName("다른 방법으로 가입한 이메일이면 로그인 오류로 처리한다")
  void rejectsEmailInUse() {
    userService.register(new User("same@mail.com", "tester", "USER", "local", "pass"));

    assertLoginError("same@mail.com", "email_in_use");
    assertThat(userRepository.count()).isEqualTo(1);
  }

  @Test
  @DisplayName("이메일이 없으면 로그인할 수 없다. 이메일로 계정을 찾으므로 남의 계정과 섞일 수 있다")
  void rejectsMissingEmail() {
    userRepository.save(new User(null, "다른 사람", "USER", "kakao", null));

    assertLoginError(null, "email_required");
  }

  @ParameterizedTest
  @CsvSource({"email_in_use,이미 가입된 이메일입니다", "email_required,이메일 제공에 동의해",
      "true,로그인에 실패했습니다"})
  @DisplayName("로그인 화면은 실패한 이유를 안내한다")
  void loginPageExplainsError(String error, String message) {
    var page = mvc.get().uri("/login").param("error", error).exchange();

    assertThat(page).hasStatusOk().model().extractingByKey("errorMessage").asString()
        .contains(message);
    assertThat(page).bodyText().contains("alert(\"");
  }

  @Test
  @DisplayName("소셜 로그인에 실패하면 오류 코드를 가지고 로그인 화면으로 간다")
  void failureRedirectsWithCode() {
    assertThat(mvc.get().uri("/login/oauth2/code/kakao").param("code", "x").param("state", "y"))
        .hasRedirectedUrl("/login?error=authorization_request_not_found");
  }

  private void assertLoginError(String email, String code) {
    assertThatThrownBy(() -> login("1", email, "홍길동"))
        .isInstanceOfSatisfying(OAuth2AuthenticationException.class,
            e -> assertThat(e.getError().getErrorCode()).isEqualTo(code));
  }

  private UserSummary login(String subject, String email, String nickname) {
    Map<String, Object> claims = new HashMap<>(Map.of("sub", subject));
    if (email != null) {
      claims.put("email", email);
    }
    if (nickname != null) {
      claims.put("nickname", nickname);
    }
    Instant now = Instant.now();
    ClientRegistration kakao = ClientRegistration.withRegistrationId("kakao")
        .clientId("id").clientSecret("secret")
        .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
        .redirectUri("http://localhost/cb").scope(List.of("openid", "account_email"))
        .authorizationUri("http://localhost/auth").tokenUri("http://localhost/token").build();
    var request = new OidcUserRequest(kakao,
        new OAuth2AccessToken(TokenType.BEARER, "token", now, now.plusSeconds(60)),
        new OidcIdToken("id-token", now, now.plusSeconds(60), claims));
    return ((UserPrincipal) oidcUserService.loadUser(request)).getSummary();
  }
}
