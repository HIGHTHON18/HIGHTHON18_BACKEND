package hyunsu.high.file.query.application;

import hyunsu.high.feedback.domain.Feedback;
import hyunsu.high.file.domain.FileDocument;
import hyunsu.high.file.query.infrastructure.FileQueryRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FileQueryService {
  private final FileQueryRepository fileQueryRepository;

  public List<FileDocument> findAllByIds(List<ObjectId> fileIdList) {
    return fileQueryRepository.findAllByIds(fileIdList);
  }

  public Map<ObjectId, FileDocument> getFileMapByFeedback(List<Feedback> feedbackList) {
    List<ObjectId> fileIdList = feedbackList.stream().map(Feedback::getFileId).toList();
    return fileQueryRepository.findAllByIds(fileIdList).stream()
        .collect(Collectors.toMap(FileDocument::getId, Function.identity()));
  }
}
