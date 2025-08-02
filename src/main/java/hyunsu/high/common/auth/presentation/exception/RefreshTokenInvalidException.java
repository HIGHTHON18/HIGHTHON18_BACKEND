package hyunsu.high.common.auth.presentation.exception;

import static hyunsu.high.common.auth.presentation.exception.AuthExceptionCode.REFRESH_TOKEN_INVALID;

import hyunsu.high.common.error.GlobalException;

public class RefreshTokenInvalidException extends GlobalException {
  public RefreshTokenInvalidException() {
    super(REFRESH_TOKEN_INVALID.getMessage(), REFRESH_TOKEN_INVALID);
  }
}
