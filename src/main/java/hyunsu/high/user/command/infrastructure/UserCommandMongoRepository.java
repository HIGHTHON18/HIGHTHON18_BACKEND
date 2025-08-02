package hyunsu.high.user.command.infrastructure;

import hyunsu.high.user.domain.User;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserCommandMongoRepository extends MongoRepository<User, ObjectId> {}
