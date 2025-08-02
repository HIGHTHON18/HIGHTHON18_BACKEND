package hyunsu.high.user.query.exception;

import static hyunsu.high.user.query.exception.UserCommandExceptionCode.USER_NOT_FOUND;

import hyunsu.high.common.error.GlobalException;

public class UserNotFoundException extends GlobalException {
  public UserNotFoundException() {
    super(USER_NOT_FOUND.getMessage(), USER_NOT_FOUND);
  }
}
