package org.spring.createa.demoproject.user.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.ModuleTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@ModuleTest
public class UserServiceTest {

  @Autowired
  UserRepository userRepository;

  @Autowired
  UserService userService;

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
}
