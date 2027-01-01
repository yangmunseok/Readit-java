package org.spring.createa.demoproject.catalog.internal.client.kakao;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import org.spring.createa.demoproject.catalog.Book;
import org.spring.createa.demoproject.catalog.internal.notation.CatalogAuthors;
import org.spring.createa.demoproject.catalog.internal.notation.CatalogTitle;

public record KakaoSearchBookResponse(Meta meta, List<Doc> documents) {

  public record Meta(@JsonProperty("pageable_count") int pageableCount) {

  }

  public record Doc(List<String> authors, String contents, String isbn, String publisher,
                    String thumbnail, String title, OffsetDateTime datetime) {

    public Book toBook() {
      CatalogTitle catalogTitle = CatalogTitle.parse(title);
      return new Book(Arrays.stream(isbn.split(" ")).toList().getLast(), catalogTitle.title(),
          catalogTitle.subtitle(), CatalogAuthors.format(String.join(",", authors)), publisher,
          Integer.toString(datetime.getYear()), contents, thumbnail, null);
    }
  }

  public List<Book> books() {
    return this.documents.stream().map(Doc::toBook).toList();
  }
}
