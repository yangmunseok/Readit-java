/**
 * 책 찾기: 검색, 상세, 인기 도서, 비슷한 책. 로그인한 사용자가 책을 조회하면 {@link BookViewed}를 발행한다. 다른 모듈에 의존하지 않는다.
 */
@ApplicationModule(allowedDependencies = {})
package org.spring.createa.demoproject.catalog;

import org.springframework.modulith.ApplicationModule;
