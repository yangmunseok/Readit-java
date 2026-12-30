package org.spring.createa.demoproject.user.internal;

import org.spring.createa.demoproject.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {

  User findUserById(int id);

  User findUserByName(String name);

  User findUserByEmailAndProvider(String email, String provider);

  boolean existsByEmail(String email);
}
