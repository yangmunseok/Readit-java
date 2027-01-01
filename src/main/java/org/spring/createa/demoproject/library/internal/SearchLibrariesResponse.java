package org.spring.createa.demoproject.library.internal;

import java.util.List;

public record SearchLibrariesResponse(Response response) {

  public record Response(List<Doc> libs) {

  }

  public record Doc(Library lib) {

  }

}
