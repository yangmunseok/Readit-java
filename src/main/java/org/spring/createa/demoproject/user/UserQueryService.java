package org.spring.createa.demoproject.user;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import org.spring.createa.demoproject.user.internal.User;
import org.spring.createa.demoproject.user.internal.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserQueryService {

  private final UserRepository userRepository;

  public UserQueryService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  /** 이름이 없는 회원은 결과에 넣지 않는다. */
  public Map<Integer, String> findNamesByIds(Collection<Integer> ids) {
    return userRepository.findAllById(ids).stream()
        .filter(user -> user.getName() != null)
        .collect(Collectors.toMap(User::getId, User::getName));
  }
}
