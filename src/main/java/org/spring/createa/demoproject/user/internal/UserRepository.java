package org.spring.createa.demoproject.user.internal;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {

  User findUserByName(String name);

  User findUserByEmailAndProvider(String email, String provider);

  boolean existsByEmail(String email);

  boolean existsByName(String name);
}
