package org.spring.createa.demoproject.service;

import com.github.benmanes.caffeine.cache.LoadingCache;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.spring.createa.demoproject.domain.Category;
import org.spring.createa.demoproject.dto.BookDTO;
import org.spring.createa.demoproject.dto.BookSearchResult;
import org.spring.createa.demoproject.dto.Library;
import org.spring.createa.demoproject.dto.response.KakaoSearchBookResponse;
import org.spring.createa.demoproject.dto.response.SearchLibrariesResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ExternalBookServiceImpl implements ExternalBookService {

  // 카카오 도서 검색 API가 허용하는 마지막 페이지
  private static final int KAKAO_MAX_PAGE = 50;

  Data4LibraryServiceApi data4LibraryServiceApi;
  KakaoBookSearchApi kakaoBookSearchApi;
  LoadingCache<Category, List<BookDTO>> bookCache;

  @Value("${api.data4library.key}")
  String authKey;

  @Value("KakaoAK ${api.kakao.key}")
  String authorization;

  String format = "json";

  public ExternalBookServiceImpl(Data4LibraryServiceApi data4LibraryServiceApi,
      KakaoBookSearchApi kakaoBookSearchApi,
      LoadingCache<Category, List<BookDTO>> bookCache) {
    this.data4LibraryServiceApi = data4LibraryServiceApi;
    this.kakaoBookSearchApi = kakaoBookSearchApi;
    this.bookCache = bookCache;
  }

  @Override
  public List<BookDTO> getRecommendations(String isbn) {
    if (isbn == null || isbn.isEmpty()) {
      return new ArrayList<>();
    }
    return data4LibraryServiceApi.getBookRecommendation(
        Arrays.stream(isbn.split(",")).reduce("", (a, b) -> a + ";" + b),
        authKey,
        format).books();
  }

  @Override
  public List<Library> findOwnerLibraries(String isbn, String region, String dtlRegion) {
    return data4LibraryServiceApi.searchLibraries(isbn, region, dtlRegion, authKey, format)
        .response()
        .libs()
        .stream()
        .map(SearchLibrariesResponse.Doc::lib)
        .toList();
  }

  @Override
  public BookSearchResult searchBooks(String query, Integer pageNo, Integer pageSize) {
    pageNo = pageNo == null ? 1 : pageNo;
    pageSize = pageSize == null ? 20 : pageSize;
    KakaoSearchBookResponse response = kakaoBookSearchApi.searchBook(query, pageNo, pageSize,
        authorization);
    int totalPages = Math.ceilDiv(response.meta().pageableCount(), pageSize);
    return new BookSearchResult(response.books(), Math.min(totalPages, KAKAO_MAX_PAGE));
  }

  @Override
  public BookDTO findBookByIsbn(String isbn) {
    return data4LibraryServiceApi.getBookByIsbn(isbn, authKey, format).books().getFirst();
  }

  @Override
  public List<BookDTO> getTop100LoanedBooks(Category category) {
    return bookCache.get(category);
  }
}
