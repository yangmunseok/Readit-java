package org.spring.createa.demoproject.user;

/** 다른 모듈에 공개하는 사용자 정보. 비밀번호와 이메일은 담지 않는다. */
public record UserSummary(int id, String name) {

}
