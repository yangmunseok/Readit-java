package org.spring.createa.demoproject.user.internal;

import org.spring.createa.demoproject.user.CurrentUser;
import org.spring.createa.demoproject.user.UserSummary;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserApiController {

  @GetMapping("/api/me")
  UserSummary me(@CurrentUser UserSummary user) {
    return user;
  }

  /** 데이터를 바꾸는 요청은 여기서 받은 token을 headerName 헤더에 담아 보내야 한다. */
  @GetMapping("/api/csrf")
  CsrfResponse csrf(CsrfToken csrfToken) {
    return new CsrfResponse(csrfToken.getHeaderName(), csrfToken.getToken());
  }

  record CsrfResponse(String headerName, String token) {

  }
}
