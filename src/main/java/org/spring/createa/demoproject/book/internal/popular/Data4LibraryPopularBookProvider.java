package org.spring.createa.demoproject.book.internal.popular;

import java.util.List;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.internal.client.data4library.Data4LibraryServiceApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 전국 도서관에서 대출이 많은 100권. */
@Component
@Profile("!test")
public class Data4LibraryPopularBookProvider implements PopularBookProvider {

  @Value("${api.data4library.key}")
  String authKey;

  String format = "json";

  Data4LibraryServiceApi data4LibraryServiceApi;

  public Data4LibraryPopularBookProvider(Data4LibraryServiceApi data4LibraryServiceApi) {
    this.data4LibraryServiceApi = data4LibraryServiceApi;
  }

  @Override
  public List<Book> getPopularBooks(Category category) {
    return data4LibraryServiceApi.getPopularBooks(100, kdc(category), authKey, format).books();
  }

  /** 정보나루가 분야를 구분하는 한국십진분류(KDC)의 첫 자리. 전체는 null이다. */
  private static String kdc(Category category) {
    return switch (category) {
      case TOTAL -> null;
      case GENERAL_WORK -> "0";
      case PHILOSOPHY -> "1";
      case RELIGION -> "2";
      case SOCIAL_SCIENCE -> "3";
      case NATURAL_SCIENCE -> "4";
      case TECHNOLOGY -> "5";
      case ART -> "6";
      case LANGUAGE -> "7";
      case LITERATURE -> "8";
      case HISTORY -> "9";
    };
  }
}
