package hyunsu.high.user.command.domain;

import hyunsu.high.user.domain.User;

public interface UserCommandRepository {
  User save(User user);
}
