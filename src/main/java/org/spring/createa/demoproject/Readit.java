package org.spring.createa.demoproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.modulith.Modulithic;

@Modulithic(sharedModules = "common")
@SpringBootApplication
public class Readit {

  public static void main(String[] args) {
    SpringApplication.run(Readit.class, args);
  }

}
