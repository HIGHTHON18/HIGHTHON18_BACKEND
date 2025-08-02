package hyunsu.high.user.query.application;

import hyunsu.high.user.domain.User;
import hyunsu.high.user.query.domain.UserQueryRepository;
import hyunsu.high.user.query.exception.UserNotFoundException;
import hyunsu.high.user.query.presentation.response.UserResponse;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserQueryService {
  private final UserQueryRepository userQueryRepository;

  public UserResponse getCurrentUser(ObjectId userId) {
    User user = getUserById(userId);
    return UserResponse.from(user);
  }

  public User getUserById(ObjectId userId) {
    return userQueryRepository.findUserById(userId).orElseThrow(UserNotFoundException::new);
  }
}
