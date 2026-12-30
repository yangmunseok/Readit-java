package org.spring.createa.demoproject.web;

import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.ExternalBookService;
import org.spring.createa.demoproject.user.User;
import org.spring.createa.demoproject.user.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class HomeController {

  private final ExternalBookService externalBookService;

  public HomeController(ExternalBookService externalBookService) {
    this.externalBookService = externalBookService;
  }

  @ModelAttribute
  User populateUser(@AuthenticationPrincipal UserPrincipal userPrincipal) {
    return userPrincipal.getUser();
  }

  @GetMapping("/")
  String home(@ModelAttribute(binding = false) User user, Model model) {
    model.addAttribute("recommendedBooks",
        externalBookService.getRecommendations(user.getBookOfInterest()));
    model.addAttribute("bookRanks",
        externalBookService.getTop100LoanedBooks(Category.TOTAL).subList(0, 6));
    return "home";
  }
}
