package org.spring.createa.demoproject.user.internal;

/** 화면에 보내는 로그인한 사용자의 정보. 비밀번호와 이메일은 담지 않는다. */
record UserSummary(int id, String name) {

}
