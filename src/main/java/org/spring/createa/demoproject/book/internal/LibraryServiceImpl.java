package org.spring.createa.demoproject.book.internal;

import java.util.List;
import org.spring.createa.demoproject.book.Library;
import org.spring.createa.demoproject.book.LibraryService;
import org.spring.createa.demoproject.book.internal.client.data4library.Data4LibraryServiceApi;
import org.spring.createa.demoproject.book.internal.client.data4library.SearchLibrariesResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LibraryServiceImpl implements LibraryService {

  private final Data4LibraryServiceApi data4LibraryServiceApi;
  private final String authKey;

  public LibraryServiceImpl(Data4LibraryServiceApi data4LibraryServiceApi,
      @Value("${api.data4library.key}") String authKey) {
    this.data4LibraryServiceApi = data4LibraryServiceApi;
    this.authKey = authKey;
  }

  @Override
  public List<Library> findOwnerLibraries(String isbn13, String region, String dtlRegion) {
    return data4LibraryServiceApi.searchLibraries(isbn13, region, dtlRegion, authKey, "json")
        .response().libs().stream().map(SearchLibrariesResponse.Doc::lib).toList();
  }
}
