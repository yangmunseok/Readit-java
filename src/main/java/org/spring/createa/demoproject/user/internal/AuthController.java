package org.spring.createa.demoproject.user.internal;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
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
  public String register(@Valid @ModelAttribute RegisterRequestBody body,
      BindingResult result, HttpServletRequest request, RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
      return backToSignup(result.getAllErrors().stream()
          .map(DefaultMessageSourceResolvable::getDefaultMessage)
          .collect(Collectors.joining(" ")), body, redirectAttributes);
    }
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
      return backToSignup(e.getMessage(), body, redirectAttributes);
    } catch (ServletException e) {
      log.error(e.getMessage(), e);
    }
    return "redirect:/";
  }


  @GetMapping("/login")
  public String login(@RequestParam(required = false) String error, Model model) {
    if (error != null) {
      model.addAttribute("errorMessage", switch (error) {
        case CustomOidcUserService.EMAIL_IN_USE ->
            "이미 가입된 이메일입니다. 처음 가입한 방법으로 로그인해 주세요.";
        case CustomOidcUserService.EMAIL_REQUIRED -> "이메일 제공에 동의해야 로그인할 수 있습니다.";
        default -> "로그인에 실패했습니다.";
      });
    }
    return LOGIN_VIEW;
  }

  @GetMapping("/signup")
  public String signup(@RequestParam(required = false) String email,
      @RequestParam(required = false) String name) {
    return SIGNUP_VIEW;
  }

  /** 실패한 이유를 보여주고, 입력한 이름과 이메일은 가입 화면에 남겨 둔다. */
  private String backToSignup(String message, RegisterRequestBody body,
      RedirectAttributes redirectAttributes) {
    redirectAttributes.addFlashAttribute("message", message);
    redirectAttributes.addFlashAttribute("name", body.name());
    redirectAttributes.addFlashAttribute("email", body.email());
    return "redirect:/signup";
  }
}
