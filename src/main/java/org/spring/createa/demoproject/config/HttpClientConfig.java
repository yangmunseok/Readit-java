package org.spring.createa.demoproject.config;

import lombok.extern.slf4j.Slf4j;
import org.spring.createa.demoproject.service.Data4LibraryServiceApi;
import org.spring.createa.demoproject.service.KakaoBookSearchApi;
import org.spring.createa.demoproject.service.NaverBookSearchApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;
import org.springframework.web.service.registry.ImportHttpServices;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Configuration(proxyBeanMethods = false)
@ImportHttpServices({Data4LibraryServiceApi.class, NaverBookSearchApi.class,
    KakaoBookSearchApi.class})
public class HttpClientConfig {

  @Bean
  RestClientHttpServiceGroupConfigurer groupConfigurer() {
    return groups -> groups.forEachClient((group, clientBuilder) ->
        clientBuilder.requestInterceptor((request, body, execution) -> {
          // 쿼리 문자열에는 API 키와 검색어가 들어 있으므로 기록하지 않는다.
          log.info("REQUEST: {} {}", request.getMethod(),
              UriComponentsBuilder.fromUri(request.getURI()).replaceQuery(null).toUriString());
          return execution.execute(request, body);
        })
    );
  }

}
