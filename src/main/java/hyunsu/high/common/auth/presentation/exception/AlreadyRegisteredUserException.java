package hyunsu.high.common.auth.presentation.exception;

import static hyunsu.high.common.auth.presentation.exception.AuthExceptionCode.ALREADY_REGISTERED_USER;

import hyunsu.high.common.error.GlobalException;

public class AlreadyRegisteredUserException extends GlobalException {

  public AlreadyRegisteredUserException() {
    super(ALREADY_REGISTERED_USER.getMessage(), ALREADY_REGISTERED_USER);
  }
}
