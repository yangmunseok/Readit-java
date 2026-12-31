package org.spring.createa.demoproject.web;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.springframework.boot.webmvc.autoconfigure.error.ErrorViewResolver;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.View;

/**
 * 브라우저로 연 주소에서 오류가 나면 상태 코드는 그대로 두고 React 앱을 돌려준다. React는 상태 코드를 알 수 없으므로
 * {@code <meta name="error-status">}로 알려준다. JSON 요청에는 쓰이지 않는다.
 */
@Component
public class SpaErrorViewResolver implements ErrorViewResolver {

  private final ClassPathResource reactApp = new ClassPathResource("static/app/index.html");

  @Override
  public ModelAndView resolveErrorView(HttpServletRequest request, HttpStatus status,
      Map<String, Object> model) {
    // 프론트엔드를 빌드하지 않았으면 Spring Boot의 기본 오류 화면을 쓴다.
    if (!reactApp.exists()) {
      return null;
    }
    String html = readReactApp().replace("<head>",
        "<head><meta name=\"error-status\" content=\"%d\">".formatted(status.value()));
    View view = (ignored, req, response) -> {
      response.setContentType("text/html;charset=UTF-8");
      response.getWriter().write(html);
    };
    return new ModelAndView(view);
  }

  private String readReactApp() {
    try {
      return reactApp.getContentAsString(StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
