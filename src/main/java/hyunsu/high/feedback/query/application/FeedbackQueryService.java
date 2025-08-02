package hyunsu.high.feedback.query.application;

import hyunsu.high.feedback.domain.Feedback;
import hyunsu.high.feedback.query.infrastructure.FeedbackQueryRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FeedbackQueryService {
  private final FeedbackQueryRepository feedbackQueryRepository;

  public Feedback getById(ObjectId id) {
    return feedbackQueryRepository.findById(id);
  }

  public List<Feedback> getRecentFeedback(ObjectId id) {
    return feedbackQueryRepository.findRecentFeedback(id);
  }

  public Feedback findById(ObjectId feedbackId) {
    return feedbackQueryRepository.findById(feedbackId);
  }
}
