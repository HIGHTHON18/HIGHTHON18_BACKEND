package hyunsu.high.file.command.exception;

import static hyunsu.high.file.command.exception.FileCommandExceptionCode.FILE_FILTERING;

import hyunsu.high.common.error.GlobalException;

public class FileFilteringException extends GlobalException {
  public FileFilteringException() {
    super(FILE_FILTERING.getMessage(), FILE_FILTERING);
  }
}
