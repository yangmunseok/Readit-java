/**
 * 맞춤 추천. {@code catalog}의 이벤트를 받아 조회 기록을 남기고, 최근에 본 책으로 추천한다.
 */
@ApplicationModule(allowedDependencies = {"catalog"})
package org.spring.createa.demoproject.recommendation;

import org.springframework.modulith.ApplicationModule;
