package org.spring.createa.demoproject.catalog.internal.client;

import org.spring.createa.demoproject.catalog.internal.client.data4library.Data4LibraryServiceApi;
import org.spring.createa.demoproject.catalog.internal.client.kakao.KakaoBookSearchApi;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration(proxyBeanMethods = false)
@ImportHttpServices({Data4LibraryServiceApi.class, KakaoBookSearchApi.class})
class CatalogClientConfig {

}
