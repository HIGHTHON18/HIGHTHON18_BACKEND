package hyunsu.high.common.auth.application.service;

import hyunsu.high.common.auth.application.dto.AuthAttributes;
import hyunsu.high.common.auth.application.jwt.TokenResult;
import hyunsu.high.common.auth.domain.RefreshToken;
import hyunsu.high.common.auth.domain.RefreshTokenRepository;
import hyunsu.high.common.auth.infrastructure.jwt.TokenProperties;
import hyunsu.high.common.auth.infrastructure.jwt.TokenProvider;
import hyunsu.high.common.auth.presentation.exception.AlreadyRegisteredUserException;
import hyunsu.high.common.auth.presentation.response.AccessTokenResponse;
import hyunsu.high.user.command.domain.UserCommandRepository;
import hyunsu.high.user.domain.User;
import hyunsu.high.user.query.domain.UserQueryRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserQueryRepository userQueryRepository;
  private final UserCommandRepository userCommandRepository;
  private final TokenProvider tokenProvider;
  private final TokenProperties tokenProperties;
  private final RefreshTokenService refreshTokenService;
  private final RefreshTokenRepository refreshTokenRepository;

  @Transactional
  public TokenResult handleLoginSuccess(AuthAttributes attributes) {
    return userQueryRepository
        .findUserByEmailAndExternalId(attributes.getEmail(), attributes.getExternalId())
        .map(user -> handleExistUser(user, attributes))
        .orElseGet(() -> handleFirstLogin(attributes));
  }

  @Transactional
  public AccessTokenResponse handleLoginSuccessWithDeviceToken(String deviceToken) {
    return userQueryRepository
            .findUserByEmailAndExternalId("test@gmail.com", deviceToken)
            .map(user -> AccessTokenResponse.of(tokenProvider.generateAccessToken(generateLoginResult(user).externalId()), tokenProperties))
            .orElseGet(() -> AccessTokenResponse.of(tokenProvider.generateAccessToken(handleFirstLoginWithDeviceToken(deviceToken).externalId()), tokenProperties));
  }

  public AccessTokenResponse reissueToken(
      HttpServletRequest request, HttpServletResponse response) {
    String reissuedExternalId = refreshTokenService.reissueBasedOnRefreshToken(request, response);
    AccessTokenResponse tokenResult =
        AccessTokenResponse.of(
            tokenProvider.generateAccessToken(reissuedExternalId), tokenProperties);
    log.info(
        "User {} accessed from IP {} and successfully reissued a token",
        maskId(reissuedExternalId),
        request.getRemoteAddr());
    return tokenResult;
  }

  public void logout(HttpServletRequest request, HttpServletResponse response) {
    refreshTokenService.invalidateRefreshToken(request, response);
    log.info("User {} logged out", maskId(request.getRemoteAddr()));
  }

  private TokenResult handleExistUser(User user, AuthAttributes attributes) {
    if (user.hasDifferentProviderWithEmail(attributes.getEmail(), attributes.getExternalId()))
      throw new AlreadyRegisteredUserException();
    return generateLoginResult(user);
  }

  private TokenResult handleFirstLoginWithDeviceToken(String deviceToken) {
    User newUser = saveNewUserWithDeviceToken(deviceToken);
    return generateLoginResult(newUser);
  }

  private TokenResult handleFirstLogin(AuthAttributes attributes) {
    User newUser = saveNewUser(attributes);
    return generateLoginResult(newUser);
  }

  private TokenResult generateLoginResult(User user) {
    String refreshToken = tokenProvider.generateRefreshToken(user.getExternalId());
    RefreshToken refreshTokenDocument =
        refreshTokenRepository
            .findByExternalId(user.getExternalId())
            .orElse(RefreshToken.of(user.getExternalId(), refreshToken));
    refreshTokenDocument.rotate(refreshToken);
    refreshTokenRepository.save(refreshTokenDocument);
    return new TokenResult(refreshToken, user.getExternalId());
  }

  private User saveNewUser(AuthAttributes attributes) {
    User user = User.save(attributes);
    return userCommandRepository.save(user);
  }

  private User saveNewUserWithDeviceToken(String deviceToken) {
    User user = User.saveWithDeviceToken(deviceToken);
    return userCommandRepository.save(user);
  }

  private String maskId(String externalId) {
    return externalId.substring(0, 4) + "****"; // 앞 4자리만 보이게 마스킹
  }
}
