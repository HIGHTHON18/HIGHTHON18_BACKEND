package hyunsu.high.file.command.exception;

import static hyunsu.high.file.command.exception.FileCommandExceptionCode.FILE_CONVERT_ERROR;

import hyunsu.high.common.error.GlobalException;

public class FileConvertErrorException extends GlobalException {
  public FileConvertErrorException() {
    super(FILE_CONVERT_ERROR.getMessage(), FILE_CONVERT_ERROR);
  }
}
