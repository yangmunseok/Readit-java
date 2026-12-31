package org.spring.createa.demoproject.user.internal;

import java.util.concurrent.ThreadLocalRandom;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

  private static final String DEFAULT_NAME = "독자";

  private final UserRepository userRepository;
  private final PasswordEncoder bCryptPasswordEncoder;

  public UserService(UserRepository userRepository, PasswordEncoder bCryptPasswordEncoder) {
    this.userRepository = userRepository;
    this.bCryptPasswordEncoder = bCryptPasswordEncoder;
  }

  public User register(User user) {
    try {
      user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
      return userRepository.save(user);
    } catch (DataIntegrityViolationException e) {
      if (userRepository.existsByEmail(user.getEmail())) {
        throw new DuplicateUserException("이미 가입된 이메일입니다.");
      }
      throw new DuplicateUserException("이미 사용된 유저네임입니다.");
    }
  }

  /** 소셜 계정으로 로그인한 회원을 찾고, 처음이면 가입시킨다. */
  public User findOrRegisterSocialUser(String email, String name, String provider) {
    User user = findByEmailAndProvider(email, provider);
    if (user == null) {
      return register(new User(email, availableName(name), "USER", provider, null));
    }
    // 예전에는 이름을 받지 못한 회원이 이름 없이 저장됐다.
    if (user.getName() == null) {
      user.setName(availableName(name));
      return userRepository.save(user);
    }
    return user;
  }

  /** 이름이 없거나 이미 쓰이고 있으면 뒤에 숫자를 붙인다. */
  private String availableName(String name) {
    boolean blank = name == null || name.isBlank();
    if (!blank && !userRepository.existsByName(name)) {
      return name;
    }
    String base = blank ? DEFAULT_NAME : name;
    // 겹칠 때마다 숫자의 범위를 넓혀 남은 이름이 없는 일을 막는다.
    for (long bound = 10_000; ; bound *= 10) {
      String candidate = base + ThreadLocalRandom.current().nextLong(1_000, bound);
      if (!userRepository.existsByName(candidate)) {
        return candidate;
      }
    }
  }

  public User findByEmailAndProvider(String email, String provider) {
    return userRepository.findUserByEmailAndProvider(email, provider);
  }

}
