package org.spring.createa.demoproject.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 서버가 살아 있는지 외부에서 확인하는 주소. */
@RestController
public class PingController {

  @GetMapping("/ping")
  String ping() {
    return "hello";
  }
}
