package fr.avenirsesr.portfolio.security.authentication.domain.service;

import fr.avenirsesr.portfolio.common.statistic.domain.model.StatisticEventPayload;
import fr.avenirsesr.portfolio.common.statistic.domain.model.enums.EStatisticEventType;
import fr.avenirsesr.portfolio.common.statistic.domain.port.output.StatisticEventPublisher;
import fr.avenirsesr.portfolio.security.authentication.domain.exception.UnauthenticatedSessionException;
import fr.avenirsesr.portfolio.security.authentication.domain.model.*;
import fr.avenirsesr.portfolio.security.authentication.domain.port.input.AuthenticationService;
import fr.avenirsesr.portfolio.security.authentication.domain.port.input.OidcService;
import fr.avenirsesr.portfolio.security.authentication.domain.port.output.AuthContextSigningPort;
import fr.avenirsesr.portfolio.security.authentication.domain.port.output.AuthorizationsPort;
import fr.avenirsesr.portfolio.security.principal.domain.model.Principal;
import fr.avenirsesr.portfolio.security.principal.domain.port.input.PrincipalService;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {

  private final OidcService oidcService;
  private final AuthContextSigningPort authContextSigningPort;
  private final AuthorizationsPort authorizationsPort;
  private final PrincipalService principalService;
  private final StatisticEventPublisher statisticEventPublisher;

  public AuthenticationServiceImpl(
      OidcService oidcService,
      AuthContextSigningPort authContextSigningPort,
      AuthorizationsPort authorizationsPort,
      PrincipalService principalService,
      StatisticEventPublisher statisticEventPublisher) {
    this.oidcService = oidcService;
    this.authContextSigningPort = authContextSigningPort;
    this.authorizationsPort = authorizationsPort;
    this.principalService = principalService;
    this.statisticEventPublisher = statisticEventPublisher;
  }

  @Override
  public String generateAuthorizationUrl(String host, String redirect, String codeChallenge) {
    return oidcService.generateAuthorizationUrl(host, redirect, codeChallenge);
  }

  @Override
  public OIDCSession createSessionFromAuthorizationCode(
      String host, String code, String codeVerifier) {
    OIDCAccessToken accessToken =
        oidcService.exchangeAuthorizationCodeForToken(host, code, codeVerifier);

    Instant accessTokenExpiresAt = Instant.now().plusSeconds(accessToken.expiresIn());

    OIDCSession oidcSession =
        new OIDCSession(
            accessToken.accessToken(),
            accessToken.refreshToken(),
            accessToken.rawIdToken(),
            accessTokenExpiresAt);
    publishLogin(oidcSession);
    return oidcSession;
  }

  private void publishLogin(OIDCSession oidcSession) {
    try {
      OIDCIntrospection introspection =
          oidcService.introspectAccessToken(oidcSession.accessToken());
      if (introspection == null || !introspection.active()) {
        return;
      }
      principalService
          .getPrincipalByLogin(introspection.uniqueSecurityName())
          .ifPresent(this::publishLoginOf);
    } catch (Exception e) {
      log.warn("Login statistic event not published: {}", e.getMessage());
    }
  }

  private void publishLoginOf(Principal principal) {
    principal
        .getCategories()
        .forEach(
            category ->
                statisticEventPublisher.publish(
                    principal.getEppn(),
                    StatisticEventPayload.of(
                        EStatisticEventType.USER_LOGGED_IN, category, null, null, null)));
  }

  @Override
  public SignedAuthContext getSignedAuthenticatedContext(OIDCSession oidcSession) {
    AuthContext authContext = getAuthenticatedContext(oidcSession);
    return authContextSigningPort.sign(authContext);
  }

  private AuthContext getAuthenticatedContext(OIDCSession oidcSession) {
    OIDCIntrospection introspection = oidcService.introspectAccessToken(oidcSession.accessToken());

    if (introspection == null || !introspection.active()) {
      throw new UnauthenticatedSessionException();
    }

    String login = introspection.uniqueSecurityName();
    return new AuthContext(
        true,
        login,
        authorizationsPort.resolveAuthorities(login),
        authorizationsPort.resolveRoles(login));
  }

  @Override
  public OIDCSession refreshSessionIfNeeded(OIDCSession oidcSession) {
    return oidcService.refreshSessionIfNeeded(oidcSession);
  }
}
