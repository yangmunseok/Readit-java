package org.spring.createa.demoproject.book.internal.client.data4library;

import java.util.List;
import org.spring.createa.demoproject.book.internal.Library;

public record SearchLibrariesResponse(Response response) {

  public record Response(List<Doc> libs) {

  }

  public record Doc(Library lib) {

  }

}
