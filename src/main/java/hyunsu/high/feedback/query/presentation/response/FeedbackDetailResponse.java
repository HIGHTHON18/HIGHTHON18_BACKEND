package hyunsu.high.feedback.query.presentation.response;

import hyunsu.high.feedback.domain.Feedback;
import java.util.List;

public record FeedbackDetailResponse(Feedback feedback, List<String> imageList) {}
