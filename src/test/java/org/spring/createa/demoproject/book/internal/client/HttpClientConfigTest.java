package org.spring.createa.demoproject.book.internal.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.service.registry.HttpServiceGroup;
import org.springframework.web.service.registry.HttpServiceGroupConfigurer.ClientCallback;
import org.springframework.web.service.registry.HttpServiceGroupConfigurer.Groups;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(OutputCaptureExtension.class)
class HttpClientConfigTest {

  private static final String PATH = "http://data4library.kr/api/loanItemSrch";
  private static final String URL = PATH + "?authKey=secret-key&isbn13=9791198363510";

  @Test
  @DisplayName("외부 API 요청 로그에 쿼리 문자열(API 키, 검색어)이 남지 않는다")
  void doesNotLogQueryString(CapturedOutput output) {
    RestClient.Builder builder = RestClient.builder();
    configure(builder);
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    server.expect(requestTo(URL)).andRespond(withSuccess());

    builder.build().get().uri(URL).retrieve().toBodilessEntity();

    server.verify();
    assertThat(output).contains("REQUEST: GET " + PATH)
        .doesNotContain("secret-key")
        .doesNotContain("9791198363510");
  }

  @SuppressWarnings("unchecked")
  private void configure(RestClient.Builder builder) {
    Groups<RestClient.Builder> groups = mock(Groups.class);
    doAnswer(invocation -> {
      ClientCallback<RestClient.Builder> callback = invocation.getArgument(0);
      callback.withClient(mock(HttpServiceGroup.class), builder);
      return null;
    }).when(groups).forEachClient(any(ClientCallback.class));

    new HttpClientConfig().groupConfigurer(JsonMapper.shared()).configureGroups(groups);
  }
}
