package org.spring.createa.demoproject.library.internal;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
class LibraryServiceImpl implements LibraryService {

  private final LibrarySearchApi librarySearchApi;
  private final String authKey;

  public LibraryServiceImpl(LibrarySearchApi librarySearchApi,
      @Value("${api.data4library.key}") String authKey) {
    this.librarySearchApi = librarySearchApi;
    this.authKey = authKey;
  }

  @Override
  public List<Library> findOwnerLibraries(String isbn13, String region, String dtlRegion) {
    return librarySearchApi.searchLibraries(isbn13, region, dtlRegion, authKey, "json")
        .response().libs().stream().map(SearchLibrariesResponse.Doc::lib).toList();
  }
}
