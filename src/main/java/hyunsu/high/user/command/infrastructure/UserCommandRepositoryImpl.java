package hyunsu.high.user.command.infrastructure;

import hyunsu.high.user.command.domain.UserCommandRepository;
import hyunsu.high.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserCommandRepositoryImpl implements UserCommandRepository {
  private final UserCommandMongoRepository userCommandMongoRepository;

  @Override
  public User save(User user) {
    return userCommandMongoRepository.save(user);
  }
}
