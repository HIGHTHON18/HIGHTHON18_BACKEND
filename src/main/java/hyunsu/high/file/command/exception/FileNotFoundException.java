package hyunsu.high.file.command.exception;

import static hyunsu.high.file.command.exception.FileCommandExceptionCode.FILE_NOT_FOUND;

import hyunsu.high.common.error.GlobalException;

public class FileNotFoundException extends GlobalException {
  public FileNotFoundException() {
    super(FILE_NOT_FOUND.getMessage(), FILE_NOT_FOUND);
  }
}
