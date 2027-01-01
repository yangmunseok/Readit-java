package org.spring.createa.demoproject.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.ModuleTest;
import org.spring.createa.demoproject.user.internal.DuplicateUserException;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserRepository;
import org.spring.createa.demoproject.user.internal.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@ModuleTest
public class UserServiceTest {

  @Autowired
  UserRepository userRepository;

  @Autowired
  UserService userService;
  @Autowired
  UserQueryService userQueryService;

  @MockitoBean
  PasswordEncoder passwordEncoder;
  User user = new User("tester@mail.com", "name", "user", "local", "pass");
  User anotherUserWithSameEmail = new User("tester@mail.com", "newname", "user", "local", "pass");
  User anotherUserWithSameUsername = new User("tester@newmail.com", "name", "user", "local",
      "pass");

  @BeforeEach
  void clearDB() {
    userRepository.deleteAll();
  }

  @Test
  void passwordEncoded() {

    when(passwordEncoder.encode("pass")).thenReturn("encoded");

    userService.register(user);

    User dbUser = userRepository.findUserByName("name");

    assertThat(dbUser.getPassword()).isEqualTo("encoded");
  }

  @Test
  void userSaved() {

    when(passwordEncoder.encode("pass")).thenReturn("encoded");

    userService.register(user);

    User dbUser = userRepository.findUserByName("name");

    assertThat(dbUser).usingRecursiveAssertion().ignoringFields("password").isEqualTo(user);
  }

  @Test
  void testFindByEmailAndProvider() {
    when(passwordEncoder.encode("pass")).thenReturn("encoded");

    userService.register(user);

    User dbUser = userService.findByEmailAndProvider("tester@mail.com", "local");
    assertThat(dbUser).usingRecursiveAssertion().ignoringFields("password").isEqualTo(user);
  }

  @Test
  void userSavedNotNull() {
    when(passwordEncoder.encode("pass")).thenReturn("encoded");

    userService.register(user);

    User dbUser = userService.findByEmailAndProvider("tester@mail.com", "google");
    assertThat(dbUser).isNull();
  }

  @Test()
  void checkEmailDuplication() {
    when(passwordEncoder.encode("pass")).thenReturn("encoded");

    userService.register(user);

    assertThatThrownBy(() -> userService.register(anotherUserWithSameEmail)).isInstanceOf(
        DuplicateUserException.class).hasMessage("이미 가입된 이메일입니다.");
  }

  @Test
  void checkUsernameDuplication() {
    when(passwordEncoder.encode("pass")).thenReturn("encoded");

    userService.register(user);

    assertThatThrownBy(() -> userService.register(anotherUserWithSameUsername)).isInstanceOf(
        DuplicateUserException.class).hasMessage("이미 사용된 유저네임입니다.");
  }

  @Test
  @DisplayName("다른 모듈에는 이름이 있는 회원의 이름만 알려준다")
  void findsNames() {
    int named = userRepository.save(user).getId();
    int nameless = userRepository.save(new User("old@mail.com", null, "USER", "kakao", null)).getId();

    assertThat(userQueryService.findNamesByIds(List.of(named, nameless, -1)))
        .isEqualTo(Map.of(named, "name"));
  }
}
