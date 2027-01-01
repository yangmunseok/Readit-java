package org.spring.createa.demoproject.book.internal.client;

import lombok.extern.slf4j.Slf4j;
import org.spring.createa.demoproject.book.internal.client.data4library.Data4LibraryServiceApi;
import org.spring.createa.demoproject.book.internal.client.kakao.KakaoBookSearchApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;
import org.springframework.web.service.registry.ImportHttpServices;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

@Slf4j
@Configuration(proxyBeanMethods = false)
@ImportHttpServices({Data4LibraryServiceApi.class, KakaoBookSearchApi.class})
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
