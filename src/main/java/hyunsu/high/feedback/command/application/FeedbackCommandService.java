package hyunsu.high.feedback.command.application;

import hyunsu.high.common.utils.EncryptionUtil;
import hyunsu.high.feedback.command.infrastructure.FeedbackCommandRepository;
import hyunsu.high.feedback.domain.Feedback;
import hyunsu.high.feedback.domain.FeedbackStatus;
import hyunsu.high.file.command.infrastructure.FileDocumentRepository;
import hyunsu.high.file.domain.FileDocument;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class FeedbackCommandService {
  private final FeedbackCommandRepository feedbackCommandRepository;
  private final FileDocumentRepository fileDocumentRepository;

  public Feedback save(Feedback feedback) {
    return feedbackCommandRepository.save(feedback);
  }

  public ObjectId saveEmpty(ObjectId userId, ObjectId fileId) {
    Feedback feedback = Feedback.saveEmptyFeedback(userId, fileId);
    Optional<FileDocument> fileDocument = fileDocumentRepository.findById(fileId);
    String title = EncryptionUtil.decrypt(fileDocument.get().getLogicalName());
    feedback.updateTitle(title);
    return feedbackCommandRepository.save(feedback).getId();
  }

  public boolean updateOverallStatus(ObjectId feedbackId, FeedbackStatus feedbackStatus) {

    return feedbackCommandRepository.updateStatus(feedbackId, feedbackStatus, "overall_status");
  }

  public boolean updateProjectStatus(ObjectId feedbackId, FeedbackStatus feedbackStatus) {

    return feedbackCommandRepository.updateStatus(feedbackId, feedbackStatus, "project_status");
  }
}
