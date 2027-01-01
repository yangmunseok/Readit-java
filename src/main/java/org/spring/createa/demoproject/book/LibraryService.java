package org.spring.createa.demoproject.book;

import java.util.List;

/** 책을 소장한 도서관을 찾는다. */
public interface LibraryService {

  List<Library> findOwnerLibraries(String isbn13, String region, String dtlRegion);
}
