/**
 * 여러 모듈의 컨트롤러와 외부 API 클라이언트가 함께 쓰는 도구. 업무 코드와 이벤트는 두지 않는다.
 *
 * <p>{@link org.spring.createa.demoproject.Readit}에서 공유 모듈로 지정해, 모든 모듈이 쓸 수 있고 모듈 테스트에도 항상 함께 뜬다.
 */
@ApplicationModule(allowedDependencies = {})
package org.spring.createa.demoproject.common;

import org.springframework.modulith.ApplicationModule;
