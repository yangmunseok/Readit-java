/**
 * 리뷰와 좋아요. 다른 모듈에 공개하는 API가 없다.
 */
@ApplicationModule(allowedDependencies = {"user"})
package org.spring.createa.demoproject.comment;

import org.springframework.modulith.ApplicationModule;
