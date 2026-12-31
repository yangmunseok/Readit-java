package org.spring.createa.demoproject;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.book.ExternalBookService;
import org.spring.createa.demoproject.comment.internal.CommentRepository;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserRepository;
import org.spring.createa.demoproject.user.internal.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ReaditTests {

  @Autowired
  MockMvcTester mvc;

  @Autowired
  ExternalBookService externalBookService;

  @Autowired
  UserService userService;

  @Autowired
  UserRepository userRepository;
  @Autowired
  CommentRepository commentRepository;

  User user = new User("tester@mail.com", "user", "user", "local", "pass");

  @BeforeEach
  void init() {
    commentRepository.deleteAll();
    userRepository.deleteAll();
    userService.register(user);
  }

  @Test
  void testNaverApi() {
    externalBookService.searchBooks("아몬드", null, null);
  }

  @Test
  void testOidcLogin() {
    mvc.get().uri("/").with(oidcLogin()).exchange();

  }


  /*
  @TestConfiguration
  static class MyConfiguration {

    UserPrincipal userPrincipal = UserPrincipal.builder()
        .user(new User("tester@mail.com", "user", "user", "local", null))
        .name("user").build();

    @Bean
    UserDetailsService testUserDetailsService() {
      return username -> {
        if (!userPrincipal.getUsername().equals(username)) {
          throw new UsernameNotFoundException("username not found");
        }
        return userPrincipal;
      };
    }
  }
  회원가입에서 db 유저를 넣는 로직을 뺴서 시간을 절약하기 위해서 만든 테스트 세팅이다.
  하지만 그냥 인메모리 db로 테스트 하는게 나을 것 같아서 주석처리를 헀다.
  학습용으로 참고하기 위해서 기록을 남겼지만 지워도 무관.
  */
}
