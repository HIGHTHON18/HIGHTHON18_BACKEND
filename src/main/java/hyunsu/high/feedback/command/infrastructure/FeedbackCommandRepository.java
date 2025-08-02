package hyunsu.high.feedback.command.infrastructure;

import hyunsu.high.feedback.domain.Feedback;
import hyunsu.high.feedback.domain.FeedbackStatus;
import java.util.Optional;
import org.bson.types.ObjectId;

public interface FeedbackCommandRepository {
  Feedback save(Feedback feedback);

  Optional<Feedback> findById(ObjectId feedbackId);

  boolean updateStatus(ObjectId feedbackId, FeedbackStatus status, String fieldName);
}
