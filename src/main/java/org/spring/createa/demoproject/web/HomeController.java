package org.spring.createa.demoproject.web;

import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.ExternalBookService;
import org.spring.createa.demoproject.user.CurrentUser;
import org.spring.createa.demoproject.user.UserSummary;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class HomeController {

  private final ExternalBookService externalBookService;
  private final SearchHistory searchHistory;

  public HomeController(ExternalBookService externalBookService, SearchHistory searchHistory) {
    this.externalBookService = externalBookService;
    this.searchHistory = searchHistory;
  }

  @ModelAttribute("user")
  UserSummary populateUser(@CurrentUser UserSummary user) {
    return user;
  }

  @GetMapping("/")
  String home(Model model) {
    model.addAttribute("recommendedBooks",
        externalBookService.getRecommendations(searchHistory.getIsbns()));
    model.addAttribute("bookRanks",
        externalBookService.getTop100LoanedBooks(Category.TOTAL).subList(0, 6));
    return "home";
  }
}
