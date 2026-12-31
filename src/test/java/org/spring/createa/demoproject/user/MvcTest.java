package org.spring.createa.demoproject.user;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.user.internal.AuthController;
import org.spring.createa.demoproject.user.internal.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(controllers = {AuthController.class})
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class MvcTest {

  @Autowired
  MockMvcTester mvc;

  @Autowired
  AuthController authController;

  @MockitoBean
  UserService userService;

  @Test
  void loginSuccessAfterRegister() {
    mvc.post()
        .uri("/register")
        .with(csrf())
        .param("name", "name")
        .param("password", "pass")
        .param("email", "tester@mail.com")
        .param("role", "ADMIN").exchange();

    verify(userService).register(argThat(user ->
        user.getName().equals("name") && user.getPassword().equals("pass")
            && user.getEmail().equals("tester@mail.com")
            && user.getRole().equals("USER")
    ));
  }
}
