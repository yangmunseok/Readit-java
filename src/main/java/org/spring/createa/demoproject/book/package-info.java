/**
 * 도서 검색, 랭킹, 비슷한 책, 소장 도서관. 로그인한 사용자가 책을 조회하면 {@link BookViewed}를 발행한다. 다른 모듈에 의존하지 않는다.
 */
@ApplicationModule(allowedDependencies = {})
package org.spring.createa.demoproject.book;

import org.springframework.modulith.ApplicationModule;
