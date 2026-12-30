package org.spring.createa.demoproject.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.spring.createa.demoproject.domain.User;
import org.spring.createa.demoproject.dto.request.RegisterRequestBody;
import org.spring.createa.demoproject.exception.DuplicateUserException;
import org.spring.createa.demoproject.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
public class AuthController {

  private final UserService userService;

  private static final String LOGIN_VIEW = "login";

  private static final String SIGNUP_VIEW = "signup";

  public AuthController(UserService userService) {
    this.userService = userService;
  }

  @GetMapping("/ping")
  @ResponseBody
  public String ping() {
    return "hello";
  }

  @PostMapping("/register")
  public String register(@ModelAttribute RegisterRequestBody body, HttpServletRequest request,
      RedirectAttributes redirectAttributes) {
    try {
      userService.register(
          new User(body.email(), body.name(), "USER", "local", body.password()));

      //세션 고정 공격을 막기 위해 기존 세션을 버리고 새 세션에서 로그인한다.
      HttpSession oldSession = request.getSession(false);
      if (oldSession != null) {
        oldSession.invalidate();
      }
      request.login(body.name(), body.password());
    } catch (DuplicateUserException e) {
      //회원가입 실패시 회원가입 실패한 이유가 화면에 출력되게 한다.
      redirectAttributes.addFlashAttribute("message", e.getMessage());

      //회원가입이 실패했을 때 실패한 유저네임과 이메일을 화원가입창에 유지시킨다.
      redirectAttributes.addFlashAttribute("name", body.name());
      redirectAttributes.addFlashAttribute("email", body.email());

      return "redirect:/signup";
    } catch (ServletException e) {
      log.error(e.getMessage(), e);
    }
    return "redirect:/";
  }


  @GetMapping("/login")
  public String login() {
    return LOGIN_VIEW;
  }

  @GetMapping("/signup")
  public String signup(@RequestParam(required = false) String email,
      @RequestParam(required = false) String name) {
    return SIGNUP_VIEW;
  }
}
