package hyunsu.high.file.command.exception;

import static hyunsu.high.file.command.exception.FileCommandExceptionCode.FILE_UPLOAD_FAILED;

import hyunsu.high.common.error.GlobalException;

public class FileUploadFailedException extends GlobalException {
  public FileUploadFailedException() {
    super(FILE_UPLOAD_FAILED.getMessage(), FILE_UPLOAD_FAILED);
  }
}
