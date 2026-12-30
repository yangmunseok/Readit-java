package org.spring.createa.demoproject.comment;

public class CommentAccessDeniedException extends RuntimeException {

  public CommentAccessDeniedException(String message) {
    super(message);
  }
}
