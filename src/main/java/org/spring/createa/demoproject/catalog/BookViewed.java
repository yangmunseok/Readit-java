package org.spring.createa.demoproject.catalog;

/** 로그인한 사용자가 책 상세 정보를 조회했을 때 발행하는 이벤트. */
public record BookViewed(int userId, String isbn13) {

}
