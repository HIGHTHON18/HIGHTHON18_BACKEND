package hyunsu.high.user.query.application;

import hyunsu.high.user.query.domain.UserQueryRepository;
import hyunsu.high.user.query.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserIdService {
  private final UserQueryRepository userQueryRepository;

  public ObjectId getCurrentUserId(String externalId) {
    return userQueryRepository
        .findUserByExternalId(externalId)
        .orElseThrow(UserNotFoundException::new)
        .getId();
  }
}
