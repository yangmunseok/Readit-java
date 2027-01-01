package org.spring.createa.demoproject.library.internal;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration(proxyBeanMethods = false)
@ImportHttpServices(LibrarySearchApi.class)
class LibraryClientConfig {

}
