package org.spring.createa.demoproject.review.internal;

class ReviewNotFoundException extends RuntimeException {

  public ReviewNotFoundException() {
    super("댓글을 찾을 수 없습니다.");
  }
}
