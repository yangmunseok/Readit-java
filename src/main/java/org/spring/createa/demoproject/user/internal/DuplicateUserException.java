package org.spring.createa.demoproject.user.internal;

class DuplicateUserException extends RuntimeException {

  public DuplicateUserException(String message) {
    super(message);
  }
}
