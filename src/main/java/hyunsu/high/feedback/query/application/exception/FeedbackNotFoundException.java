package hyunsu.high.feedback.query.application.exception;

import hyunsu.high.common.error.GlobalException;

public class FeedbackNotFoundException extends GlobalException {
  public FeedbackNotFoundException() {
    super(
        FeedbackQueryExceptionCode.FEEDBACK_NOT_FOUND.getMessage(),
        FeedbackQueryExceptionCode.FEEDBACK_NOT_FOUND);
  }
}
