package hyunsu.high.common.auth.presentation.exception;

import static hyunsu.high.common.auth.presentation.exception.AuthExceptionCode.AUTHENTICATION_REQUIRED;

import hyunsu.high.common.error.GlobalException;

public class AuthenticationRequiredException extends GlobalException {
  public AuthenticationRequiredException() {
    super(AUTHENTICATION_REQUIRED.getMessage(), AUTHENTICATION_REQUIRED);
  }
}
