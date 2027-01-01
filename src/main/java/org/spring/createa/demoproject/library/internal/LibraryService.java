package org.spring.createa.demoproject.library.internal;

import java.util.List;

/** 책을 소장한 도서관을 찾는다. */
interface LibraryService {

  List<Library> findOwnerLibraries(String isbn13, String region, String dtlRegion);
}
