package hyunsu.high.feedback.command.infrastructure;

import hyunsu.high.feedback.domain.Feedback;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FeedbackCommandMongoRepository extends MongoRepository<Feedback, ObjectId> {}
