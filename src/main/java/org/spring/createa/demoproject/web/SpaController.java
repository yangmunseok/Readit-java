package org.spring.createa.demoproject.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** React로 옮긴 화면의 주소를 React 앱으로 보낸다. 화면을 옮길 때마다 주소를 추가한다. */
@Controller
public class SpaController {

  @GetMapping({"/", "/books", "/books/popular", "/books/{isbn13}", "/login",
      "/login/success", "/signup"})
  String reactApp() {
    return "forward:/app/index.html";
  }
}
