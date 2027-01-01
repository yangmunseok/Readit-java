package org.spring.createa.demoproject.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;
import org.springframework.web.util.HtmlUtils;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.jdk.StringDeserializer;
import tools.jackson.databind.deser.std.StdScalarDeserializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

/**
 * 모든 모듈의 외부 API 클라이언트에 적용하는 설정. 클라이언트는 쓰는 모듈이 {@code @ImportHttpServices}로 등록한다.
 */
@Slf4j
@Configuration(proxyBeanMethods = false)
public class HttpClientConfig {

  @Bean
  RestClientHttpServiceGroupConfigurer groupConfigurer(JsonMapper jsonMapper) {
    JsonMapper externalApiMapper = jsonMapper.rebuild()
        .addModule(new SimpleModule("html-unescape")
            .addDeserializer(String.class, new HtmlUnescapingDeserializer()))
        .build();
    return groups -> groups.forEachClient((group, clientBuilder) -> clientBuilder
        .configureMessageConverters(converters -> converters.registerDefaults()
            .withJsonConverter(new JacksonJsonHttpMessageConverter(externalApiMapper)))
        .requestInterceptor((request, body, execution) -> {
          // 쿼리 문자열에는 API 키와 검색어가 들어 있으므로 기록하지 않는다.
          log.info("REQUEST: {} {}", request.getMethod(),
              UriComponentsBuilder.fromUri(request.getURI()).replaceQuery(null).toUriString());
          return execution.execute(request, body);
        })
    );
  }

  /**
   * 외부 API가 {@code &lt;}, {@code &middot;}처럼 HTML로 바꿔 보낸 글자를 원래 문자로 되돌린다.
   */
  static class HtmlUnescapingDeserializer extends StdScalarDeserializer<String> {

    HtmlUnescapingDeserializer() {
      super(String.class);
    }

    @Override
    public String deserialize(JsonParser parser, DeserializationContext context) {
      String text = StringDeserializer.instance.deserialize(parser, context);
      // HtmlUtils는 &apos;를 모른다.
      return text == null ? null : HtmlUtils.htmlUnescape(text.replace("&apos;", "'"));
    }
  }

}
