package org.spring.createa.demoproject;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

/** 모든 모듈의 외부 API 클라이언트에 적용하는 설정. 클라이언트는 쓰는 모듈이 {@code @ImportHttpServices}로 등록한다. */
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

}
