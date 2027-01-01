/**
 * 사용자가 조회한 책 기록. {@code book}의 이벤트를 받아 남긴다.
 */
@ApplicationModule(allowedDependencies = {"book"})
package org.spring.createa.demoproject.history;

import org.springframework.modulith.ApplicationModule;
