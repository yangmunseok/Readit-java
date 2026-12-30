package org.spring.createa.demoproject.web;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.spring.createa.demoproject.book.BookDTO;
import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.ExternalBookService;
import org.spring.createa.demoproject.history.ViewHistoryService;
import org.spring.createa.demoproject.user.CurrentUser;
import org.spring.createa.demoproject.user.UserSummary;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Slf4j
@Controller
public class HomeController {

  private final ExternalBookService externalBookService;
  private final ViewHistoryService viewHistoryService;

  public HomeController(ExternalBookService externalBookService,
      ViewHistoryService viewHistoryService) {
    this.externalBookService = externalBookService;
    this.viewHistoryService = viewHistoryService;
  }

  @ModelAttribute("user")
  UserSummary populateUser(@CurrentUser UserSummary user) {
    return user;
  }

  @GetMapping("/")
  String home(@CurrentUser UserSummary user, Model model) {
    model.addAttribute("recommendedBooks", recommendedBooks(user));
    model.addAttribute("bookRanks",
        externalBookService.getTop100LoanedBooks(Category.TOTAL).subList(0, 6));
    return "home";
  }

  // 조회 기록은 계속 남으므로, 추천 API가 실패해도 홈 화면은 열려야 한다.
  private List<BookDTO> recommendedBooks(UserSummary user) {
    try {
      return externalBookService.getRecommendations(
          String.join(",", viewHistoryService.findRecentIsbns(user.id())));
    } catch (RuntimeException e) {
      log.warn("추천 도서를 불러오지 못했습니다: {}", e.getMessage());
      return List.of();
    }
  }
}
