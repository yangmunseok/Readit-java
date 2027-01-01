package org.spring.createa.demoproject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.spring.createa.demoproject.user.internal.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.json.JsonMapper;

/** MockMvc는 오류가 났을 때 /error로 넘기지 않으므로 실제 서버를 띄워 확인한다. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ErrorPageTest {

  private static final String SIGNUP_BODY = """
      {"name": "독자", "email": "tester@mail.com", "password": "pass"}""";

  @LocalServerPort
  int port;
  @Autowired
  JsonMapper jsonMapper;
  @MockitoBean
  UserRepository userRepository;

  HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();

  @Test
  @DisplayName("브라우저로 연 주소가 없으면 404와 함께 React 화면을 돌려주고 상태 코드를 알려준다")
  void notFoundPage() throws Exception {
    var response = client.send(request("/app/none.html").header("Accept", "text/html").build(),
        BodyHandlers.ofString());

    assertThat(response.statusCode()).isEqualTo(404);
    assertThat(response.headers().firstValue("Content-Type")).hasValueSatisfying(
        type -> assertThat(type).startsWith("text/html"));
    assertThat(response.body()).contains("<meta name=\"error-status\" content=\"404\">",
        "<div id=\"root\">");
  }

  @ParameterizedTest
  @ValueSource(strings = {"text/html", "application/json"})
  @DisplayName("로그인하지 않은 요청이 서버 오류로 실패해도 로그인 화면으로 보내지 않고 500으로 답한다")
  void serverError(String accept) throws Exception {
    when(userRepository.save(any())).thenThrow(new IllegalStateException("비밀 정보"));

    var response = signup(accept);

    assertThat(response.statusCode()).isEqualTo(500);
    assertThat(response.body()).contains("500").doesNotContain("비밀 정보");
    assertThat(response.body().contains("<div id=\"root\">")).isEqualTo(accept.equals("text/html"));
  }

  private HttpResponse<String> signup(String accept) throws Exception {
    var csrf = jsonMapper.readTree(
        client.send(request("/api/csrf").build(), BodyHandlers.ofString()).body());
    return client.send(request("/api/signup").header("Accept", accept)
        .header("Content-Type", "application/json")
        .header(csrf.get("headerName").asString(), csrf.get("token").asString())
        .POST(BodyPublishers.ofString(SIGNUP_BODY)).build(), BodyHandlers.ofString());
  }

  private HttpRequest.Builder request(String path) {
    return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
  }
}
