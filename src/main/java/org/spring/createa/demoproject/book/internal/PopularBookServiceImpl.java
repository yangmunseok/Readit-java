package org.spring.createa.demoproject.book.internal;

import com.github.benmanes.caffeine.cache.LoadingCache;
import java.util.List;
import org.spring.createa.demoproject.book.BookDTO;
import org.spring.createa.demoproject.book.Category;
import org.spring.createa.demoproject.book.PopularBookService;
import org.springframework.stereotype.Service;

/** {@link PopularBookProvider}에서 가져온 목록을 캐시에서 꺼내 준다. */
@Service
public class PopularBookServiceImpl implements PopularBookService {

  private final LoadingCache<Category, List<BookDTO>> popularBookCache;

  public PopularBookServiceImpl(LoadingCache<Category, List<BookDTO>> popularBookCache) {
    this.popularBookCache = popularBookCache;
  }

  @Override
  public List<BookDTO> getPopularBooks(Category category) {
    return popularBookCache.get(category);
  }
}
