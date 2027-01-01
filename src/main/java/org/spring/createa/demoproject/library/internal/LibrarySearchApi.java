package org.spring.createa.demoproject.library.internal;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/** 도서관 정보나루의 소장 도서관 API. */
@HttpExchange("http://data4library.kr/api/")
public interface LibrarySearchApi {

  @GetExchange("/libSrchByBook")
  SearchLibrariesResponse searchLibraries(@RequestParam String isbn, @RequestParam String region,
      @RequestParam String dtl_region,
      @RequestParam String authKey, @RequestParam String format);
}
