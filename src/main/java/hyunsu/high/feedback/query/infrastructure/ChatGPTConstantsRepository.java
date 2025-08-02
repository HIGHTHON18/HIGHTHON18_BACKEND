package hyunsu.high.feedback.query.infrastructure;

import hyunsu.high.feedback.domain.ChatGPTConstants;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatGPTConstantsRepository extends MongoRepository<ChatGPTConstants, ObjectId> {
  Optional<ChatGPTConstants> findTopByOrderByCreatedAtDesc();
}
