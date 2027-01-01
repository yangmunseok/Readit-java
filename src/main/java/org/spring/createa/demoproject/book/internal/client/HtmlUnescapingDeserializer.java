package org.spring.createa.demoproject.book.internal.client;

import org.springframework.web.util.HtmlUtils;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.jdk.StringDeserializer;
import tools.jackson.databind.deser.std.StdScalarDeserializer;

/** 외부 API가 {@code &lt;}, {@code &middot;}처럼 HTML로 바꿔 보낸 글자를 원래 문자로 되돌린다. */
class HtmlUnescapingDeserializer extends StdScalarDeserializer<String> {

  HtmlUnescapingDeserializer() {
    super(String.class);
  }

  @Override
  public String deserialize(JsonParser parser, DeserializationContext context) {
    String text = StringDeserializer.instance.deserialize(parser, context);
    // HtmlUtils는 &apos;를 모른다.
    return text == null ? null : HtmlUtils.htmlUnescape(text.replace("&apos;", "'"));
  }
}
