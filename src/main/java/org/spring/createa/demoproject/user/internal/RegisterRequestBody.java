package org.spring.createa.demoproject.user.internal;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;

public record RegisterRequestBody(
    @NotBlank(message = "이름을 입력해 주세요.")
    @Size(max = 255, message = "이름이 너무 깁니다.") String name,
    @NotBlank(message = "이메일을 입력해 주세요.")
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    @Size(max = 255, message = "이메일이 너무 깁니다.") String email,
    @NotBlank(message = "비밀번호를 입력해 주세요.") String password) {

  private static final int BCRYPT_MAX_BYTES = 72;

  @AssertTrue(message = "비밀번호가 너무 깁니다.")
  boolean isPasswordWithinLimit() {
    return password == null
        || password.getBytes(StandardCharsets.UTF_8).length <= BCRYPT_MAX_BYTES;
  }
}
