package org.spring.createa.demoproject.common;

import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** JSON API의 오류를 ProblemDetail로 돌려준다. 화면 컨트롤러는 기존 오류 페이지를 그대로 쓴다. */
@Slf4j
@RestControllerAdvice(annotations = RestController.class)
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
      HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    ProblemDetail problem = ex.getBody();
    problem.setDetail(ex.getAllErrors().stream()
        .map(DefaultMessageSourceResolvable::getDefaultMessage).collect(Collectors.joining(" ")));
    return handleExceptionInternal(ex, problem, headers, status, request);
  }

  @Override
  protected ResponseEntity<Object> handleHandlerMethodValidationException(
      HandlerMethodValidationException ex, HttpHeaders headers, HttpStatusCode status,
      WebRequest request) {
    ProblemDetail problem = ex.getBody();
    problem.setDetail(ex.getAllErrors().stream()
        .map(MessageSourceResolvable::getDefaultMessage).collect(Collectors.joining(" ")));
    return handleExceptionInternal(ex, problem, headers, status, request);
  }

  @ExceptionHandler
  ProblemDetail handleExternalApiFailure(RestClientException ex) {
    log.warn("외부 API 호출 실패: {}", ex.getMessage());
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
        "도서 정보를 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.");
  }
}
