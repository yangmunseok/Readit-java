package org.spring.createa.demoproject.user.internal;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class CustomOidcUserService extends OidcUserService {

  static final String EMAIL_REQUIRED = "email_required";
  static final String EMAIL_IN_USE = "email_in_use";

  private final UserService userService;

  public CustomOidcUserService(UserService userService) {
    this.userService = userService;
  }

  @Override
  public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
    OidcUser oidcUser = super.loadUser(userRequest);
    return UserPrincipal.builder()
        .user(findOrRegister(oidcUser, userRequest.getClientRegistration().getRegistrationId()))
        .name(oidcUser.getName())
        .attributes(oidcUser.getAttributes())
        .claims(oidcUser.getClaims())
        .oidcUserInfo(oidcUser.getUserInfo())
        .oidcIdToken(oidcUser.getIdToken())
        .build();
  }

  private User findOrRegister(OidcUser oidcUser, String provider) {
    String email = oidcUser.getEmail();
    // 이메일로 계정을 찾는다. 없는 채로 찾으면 이메일이 없는 다른 사람의 계정이 나온다.
    if (email == null || email.isBlank()) {
      throw new OAuth2AuthenticationException(new OAuth2Error(EMAIL_REQUIRED));
    }
    String name = oidcUser.getFullName() == null ? oidcUser.getNickName() : oidcUser.getFullName();
    try {
      return userService.findOrRegisterSocialUser(email, name, provider);
    } catch (DuplicateUserException e) {
      throw new OAuth2AuthenticationException(new OAuth2Error(EMAIL_IN_USE), e);
    }
  }
}
