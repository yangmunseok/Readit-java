package org.spring.createa.demoproject.library.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.spring.createa.demoproject.ModuleTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;

@ModuleTest
@DisplayName("외부 API가 HTML로 바꿔 보낸 글자를 원래 문자로 되돌린다")
class LibraryTextTest {

  private static String responseBody;

  @Autowired
  LibraryService libraryService;

  @Test
  void library() {
    responseBody = """
        {"response": {"libs": [{"lib": {"libName": "문학&middot;예술 도서관", "address": "A&amp;B 빌딩",
          "tel": "02", "homepage": "https://example.com/?a=1&amp;b=2",
          "operationTime": "평일&nbsp;09:00", "closed": "&lt;월요일&gt; &middot; 공휴일"}}]}}""";

    assertThat(libraryService.findOwnerLibraries("9788936434267", "11", "11010"))
        .containsExactly(new Library("문학·예술 도서관", "A&B 빌딩", "02",
            "https://example.com/?a=1&b=2", "평일\u00a009:00", "<월요일> · 공휴일"));
  }

  /** 실제 설정으로 만든 클라이언트에서 네트워크 호출만 준비한 응답으로 바꾼다. */
  @TestConfiguration
  static class FakeApi {

    @Bean
    RestClientHttpServiceGroupConfigurer fakeResponses() {
      return groups -> groups.forEachClient((group, builder) ->
          builder.requestInterceptor((request, body, execution) -> {
            var response = new MockClientHttpResponse(
                responseBody.getBytes(StandardCharsets.UTF_8), HttpStatus.OK);
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return response;
          }));
    }
  }
}
