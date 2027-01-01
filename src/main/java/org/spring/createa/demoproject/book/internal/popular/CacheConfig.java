package org.spring.createa.demoproject.book.internal.popular;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import java.time.Duration;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.PopularBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class CacheConfig {

  @Bean
  LoadingCache<Category, List<Book>> popularBookCache(
      @Autowired PopularBookProvider popularBookProvider) {
    return Caffeine
        .newBuilder()
        .maximumSize(50)
        .refreshAfterWrite(Duration.ofDays(1))
        .build((category) -> {
          log.info("Cache Miss : {}", category);
          return popularBookProvider.getPopularBooks(category);
        });
  }


  @Bean
  CommandLineRunner init(@Autowired PopularBookService popularBookService) {
    return args -> {
      log.info("init book");
      for (Category category : Category.values()) {
        // 못 불러온 분류는 처음 조회할 때 다시 불러온다.
        try {
          popularBookService.getPopularBooks(category);
        } catch (RuntimeException e) {
          log.warn("{} 인기 도서를 불러오지 못했습니다: {}", category, e.getClass().getSimpleName());
        }
      }
    };
  }

}
