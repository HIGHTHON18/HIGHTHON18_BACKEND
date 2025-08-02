package hyunsu.high.user.query.presentation;

import hyunsu.high.common.auth.annotation.CurrentUserId;
import hyunsu.high.common.auth.application.service.AuthService;
import hyunsu.high.common.auth.presentation.response.AccessTokenResponse;
import hyunsu.high.common.error.CustomResponse;
import hyunsu.high.user.query.application.UserQueryService;
import hyunsu.high.user.query.presentation.response.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User", description = "사용자 관련 API")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserQueryController {
  private final UserQueryService userQueryService;
  private final AuthService authService;

  @GetMapping("/get-token")
  public CustomResponse<AccessTokenResponse> getToken(@RequestParam("deviceToken") String deviceToken) {
    return new CustomResponse<>(authService.handleLoginSuccessWithDeviceToken(deviceToken));
  }

  @GetMapping("/me")
  @Operation(summary = "현재 로그인한 사용자 정보 조회", description = "현재 로그인한 사용자 정보 조회 API [담당자 : 이한음]")
  public CustomResponse<UserResponse> me(@CurrentUserId ObjectId currentUserId) {
    UserResponse response = userQueryService.getCurrentUser(currentUserId);
    return new CustomResponse<>(response);
  }
}
