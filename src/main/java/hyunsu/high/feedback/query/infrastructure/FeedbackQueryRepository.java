package hyunsu.high.feedback.query.infrastructure;

import hyunsu.high.feedback.domain.Feedback;
import java.util.List;
import org.bson.types.ObjectId;

public interface FeedbackQueryRepository {
  Feedback findById(ObjectId feedbackId);

  List<Feedback> findRecentFeedback(ObjectId userId);
}
