package org.spring.createa.demoproject.service;

import org.spring.createa.demoproject.dto.response.GetBookRecommendationResponse;
import org.spring.createa.demoproject.dto.response.PopularBookResponse;
import org.spring.createa.demoproject.dto.response.SearchDetailResponse;
import org.spring.createa.demoproject.dto.response.SearchLibrariesResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@Service
@HttpExchange(value = "http://data4library.kr/api/")
public interface Data4LibraryServiceApi {

  @GetExchange("/srchDtlList")
  SearchDetailResponse getBookByIsbn(@RequestParam String isbn13, @RequestParam String authKey,
      @RequestParam String format);


  @GetExchange("/loanItemSrch")
  PopularBookResponse getPopularBooks(@RequestParam(required = false) Integer pageSize,
      @RequestParam(required = false) String kdc, @RequestParam String authKey,
      @RequestParam String format);

  @GetExchange("/recommandList")
  GetBookRecommendationResponse getBookRecommendation(@RequestParam String isbn13,
      @RequestParam String authKey, @RequestParam String format);

  @GetExchange("/libSrchByBook")
  SearchLibrariesResponse searchLibraries(@RequestParam String isbn, @RequestParam String region,
      @RequestParam String dtl_region,
      @RequestParam String authKey, @RequestParam String format);
}