package hyunsu.high.user.query.domain;

import hyunsu.high.user.domain.User;
import java.util.Optional;
import org.bson.types.ObjectId;

public interface UserQueryRepository {
  Optional<User> findUserById(ObjectId id);

  Optional<User> findUserByExternalId(String externalId);

  Optional<User> findUserByEmailAndExternalId(String email, String externalId);
}
