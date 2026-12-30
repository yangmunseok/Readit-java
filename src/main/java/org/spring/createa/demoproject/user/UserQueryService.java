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

  public Map<Integer, String> findNamesByIds(Collection<Integer> ids) {
    return userRepository.findAllById(ids).stream()
        .collect(Collectors.toMap(User::getId, User::getName));
  }
}
