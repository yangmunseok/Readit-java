package org.spring.createa.demoproject.user;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.comment.internal.CommentRepository;
import org.spring.createa.demoproject.user.internal.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ControllerTest {

  @Autowired
  MockMvcTester mvc;

  @Autowired
  UserRepository userRepository;
  @Autowired
  CommentRepository commentRepository;

  @BeforeEach
  void init() {
    commentRepository.deleteAll();
    userRepository.deleteAll();
  }


  @Test
  void loginSuccessAfterRegister() {
    mvc.post()
        .uri("/register")
        .with(csrf())
        .param("name", "name")
        .param("password", "pass")
        .param("email", "tester@mail.com")
        .param("role", "local").exchange().assertThat()
        .hasStatus3xxRedirection()
        .redirectedUrl().isEqualTo("/");
  }
  // verify등으로 테스트하는거는 컨트롤러에서 실행하는 서비스를 확인하는게 좋겠다. 왜냐하면 input을 예측하기 힘듬
}
