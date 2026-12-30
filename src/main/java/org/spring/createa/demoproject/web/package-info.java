/**
 * 여러 모듈을 합치는 화면. 다른 모듈은 이 모듈에 의존할 수 없다.
 */
@ApplicationModule(allowedDependencies = {"book", "comment", "history", "user"})
package org.spring.createa.demoproject.web;

import org.springframework.modulith.ApplicationModule;
