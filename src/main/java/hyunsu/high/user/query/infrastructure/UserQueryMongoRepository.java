package hyunsu.high.user.query.infrastructure;

import hyunsu.high.user.domain.User;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserQueryMongoRepository extends MongoRepository<User, ObjectId> {
  Optional<User> findUserByEmailAndExternalId(String email, String externalId);

  Optional<User> findByExternalId(String externalId);
}
