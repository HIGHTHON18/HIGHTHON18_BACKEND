package hyunsu.high.common.auth.application.service;

import hyunsu.high.common.auth.domain.CustomUserDetails;
import hyunsu.high.user.domain.User;
import hyunsu.high.user.query.domain.UserQueryRepository;
import hyunsu.high.user.query.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OAuth2UserDetailsService implements UserDetailsService {
  private final UserQueryRepository userQueryRepository;

  @Override
  public UserDetails loadUserByUsername(String externalId) throws UsernameNotFoundException {
    User user =
        userQueryRepository
            .findUserByExternalId(externalId)
            .orElseThrow(UserNotFoundException::new);
    return new CustomUserDetails(user.getId());
  }
}
