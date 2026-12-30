package org.spring.createa.demoproject.user.internal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.access.RequestMatcherDelegatingAccessDeniedHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.util.UriComponentsBuilder;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  CustomOidcUserService customOidcUserService;
  UserRepository userRepository;

  public SecurityConfig(CustomOidcUserService customOidcUserService,
      UserRepository userRepository) {
    this.customOidcUserService = customOidcUserService;
    this.userRepository = userRepository;
  }

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) {
    // JSON API는 로그인 화면이나 오류 페이지로 보내지 않고 상태 코드만 돌려준다.
    RequestMatcher api = PathPatternRequestMatcher.withDefaults().matcher("/api/**");
    LinkedHashMap<RequestMatcher, AccessDeniedHandler> deniedHandlers = new LinkedHashMap<>();
    deniedHandlers.put(api, (request, response, e) ->
        response.setStatus(HttpStatus.FORBIDDEN.value()));

    return httpSecurity
        .exceptionHandling(exceptions -> exceptions
            .defaultAuthenticationEntryPointFor(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), api)
            .accessDeniedHandler(new RequestMatcherDelegatingAccessDeniedHandler(deniedHandlers,
                new AccessDeniedHandlerImpl())))
        .authorizeHttpRequests(
            auth -> auth.requestMatchers("/register", "/ping", "/login", "/signup",
                    "/oauth2",
                    "/app.css",
                    "/images/**",
                    "/fonts/**").permitAll()
                .anyRequest()
                .authenticated())
        .formLogin(
            form -> form.loginPage("/login").loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true).failureUrl("/login?error=true"))
        .oauth2Login(oauth -> oauth.loginPage("/login").defaultSuccessUrl("/", true)
            .failureHandler(this::redirectToLoginWithCode)
            .userInfoEndpoint(user -> user.oidcUserService(customOidcUserService)))
        .build();
  }

  /** 로그인 화면이 실패한 이유를 안내할 수 있게 오류 코드를 넘긴다. */
  private void redirectToLoginWithCode(HttpServletRequest request, HttpServletResponse response,
      AuthenticationException e) throws IOException {
    String code = e instanceof OAuth2AuthenticationException oauth2
        ? oauth2.getError().getErrorCode() : "true";
    response.sendRedirect(UriComponentsBuilder.fromPath(request.getContextPath() + "/login")
        .queryParam("error", "{code}").encode().buildAndExpand(code).toUriString());
  }

  @Bean
  UserDetailsService userDetailsService() {
    return (username -> {
      User user = userRepository.findUserByName(username);
      if (user == null) {
        throw new UsernameNotFoundException("username not found");
      }
      return UserPrincipal.builder().user(user).name(user.getName()).build();
    });
  }
}
