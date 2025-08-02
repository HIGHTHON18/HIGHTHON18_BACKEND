package hyunsu.high.feedback.command.application.exception;

import hyunsu.high.common.error.GlobalException;

public class OCRResultNotFoundException extends GlobalException {
  public OCRResultNotFoundException() {
    super(
        FeedbackCommandExceptionCode.OCR_NOT_FOUND.getMessage(),
        FeedbackCommandExceptionCode.OCR_NOT_FOUND);
  }
}
