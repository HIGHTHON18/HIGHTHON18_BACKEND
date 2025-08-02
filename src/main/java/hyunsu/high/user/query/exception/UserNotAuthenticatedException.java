package hyunsu.high.user.query.exception;

import static hyunsu.high.user.query.exception.UserCommandExceptionCode.USER_NOT_AUTHENTICATED;

import hyunsu.high.common.error.GlobalException;

public class UserNotAuthenticatedException extends GlobalException {
  public UserNotAuthenticatedException() {
    super(USER_NOT_AUTHENTICATED.getMessage(), USER_NOT_AUTHENTICATED);
  }
}
