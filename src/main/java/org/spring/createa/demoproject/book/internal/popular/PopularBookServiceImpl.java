package org.spring.createa.demoproject.book.internal.popular;

import com.github.benmanes.caffeine.cache.LoadingCache;
import java.util.List;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.PopularBookService;
import org.springframework.stereotype.Service;

/** {@link PopularBookProvider}에서 가져온 목록을 캐시에서 꺼내 준다. */
@Service
public class PopularBookServiceImpl implements PopularBookService {

  private final LoadingCache<Category, List<Book>> popularBookCache;

  public PopularBookServiceImpl(LoadingCache<Category, List<Book>> popularBookCache) {
    this.popularBookCache = popularBookCache;
  }

  @Override
  public List<Book> getPopularBooks(Category category) {
    return popularBookCache.get(category);
  }
}
