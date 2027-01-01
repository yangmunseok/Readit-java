package org.spring.createa.demoproject.book.internal;

import java.util.Optional;
import org.spring.createa.demoproject.book.Book;
import org.spring.createa.demoproject.book.BookSearchResult;
import org.spring.createa.demoproject.book.BookSearchService;
import org.spring.createa.demoproject.book.internal.client.data4library.Data4LibraryServiceApi;
import org.spring.createa.demoproject.book.internal.client.kakao.KakaoBookSearchApi;
import org.spring.createa.demoproject.book.internal.client.kakao.KakaoSearchBookResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** 검색은 카카오, 책 한 권의 정보는 도서관 정보나루에서 가져온다. */
@Service
public class BookSearchServiceImpl implements BookSearchService {

  // 카카오 도서 검색 API가 허용하는 마지막 페이지
  private static final int KAKAO_MAX_PAGE = 50;

  private final KakaoBookSearchApi kakaoBookSearchApi;
  private final Data4LibraryServiceApi data4LibraryServiceApi;
  private final String kakaoAuthorization;
  private final String data4LibraryKey;

  public BookSearchServiceImpl(KakaoBookSearchApi kakaoBookSearchApi,
      Data4LibraryServiceApi data4LibraryServiceApi,
      @Value("KakaoAK ${api.kakao.key}") String kakaoAuthorization,
      @Value("${api.data4library.key}") String data4LibraryKey) {
    this.kakaoBookSearchApi = kakaoBookSearchApi;
    this.data4LibraryServiceApi = data4LibraryServiceApi;
    this.kakaoAuthorization = kakaoAuthorization;
    this.data4LibraryKey = data4LibraryKey;
  }

  @Override
  public BookSearchResult searchBooks(String query, Integer pageNo, Integer pageSize) {
    pageNo = pageNo == null ? 1 : pageNo;
    pageSize = pageSize == null ? 20 : pageSize;
    KakaoSearchBookResponse response = kakaoBookSearchApi.searchBook(query, pageNo, pageSize,
        kakaoAuthorization);
    int totalPages = Math.ceilDiv(response.meta().pageableCount(), pageSize);
    return new BookSearchResult(response.books(), Math.min(totalPages, KAKAO_MAX_PAGE));
  }

  @Override
  public Optional<Book> findBookByIsbn(String isbn13) {
    return data4LibraryServiceApi.getBookByIsbn(isbn13, data4LibraryKey, "json").books()
        .stream().findFirst();
  }
}
