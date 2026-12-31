package org.spring.createa.demoproject.user.internal;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.spring.createa.demoproject.user.CurrentUser;
import org.spring.createa.demoproject.user.UserSummary;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 로그인({@code POST /api/login})은 컨트롤러가 아니라 {@link SecurityConfig}의 폼 로그인 필터가 처리한다. */
@Slf4j
@RestController
public class UserApiController {

  private final UserService userService;

  public UserApiController(UserService userService) {
    this.userService = userService;
  }

  /** 로그인하지 않았으면 본문 없이 204로 답한다. */
  @GetMapping("/api/me")
  ResponseEntity<UserSummary> me(@CurrentUser UserSummary user) {
    return user == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(user);
  }

  /** 데이터를 바꾸는 요청은 여기서 받은 token을 headerName 헤더에 담아 보내야 한다. */
  @GetMapping("/api/csrf")
  CsrfResponse csrf(CsrfToken csrfToken) {
    return new CsrfResponse(csrfToken.getHeaderName(), csrfToken.getToken());
  }

  /** 가입하고 바로 로그인한다. 세션이 바뀌므로 그 뒤의 요청에는 CSRF 토큰을 새로 받아야 한다. */
  @PostMapping("/api/signup")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void signup(@Valid @RequestBody RegisterRequestBody body, HttpServletRequest request) {
    userService.register(new User(body.email(), body.name(), "USER", "local", body.password()));

    // 세션 고정 공격을 막기 위해 기존 세션을 버리고 새 세션에서 로그인한다.
    HttpSession oldSession = request.getSession(false);
    if (oldSession != null) {
      oldSession.invalidate();
    }
    try {
      request.login(body.name(), body.password());
    } catch (ServletException e) {
      // 가입은 끝났으므로 오류로 답하지 않는다. 홈으로 가면 로그인 화면이 나온다.
      log.error("가입 후 자동 로그인 실패", e);
    }
  }

  @ExceptionHandler
  ProblemDetail handleDuplicate(DuplicateUserException e) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
  }

  record CsrfResponse(String headerName, String token) {

  }
}
