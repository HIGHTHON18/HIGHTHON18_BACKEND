package hyunsu.high.user.domain;

import static lombok.AccessLevel.PRIVATE;
import static lombok.AccessLevel.PROTECTED;

import hyunsu.high.common.auth.application.dto.AuthAttributes;
import hyunsu.high.common.domain.BaseTimeDocument;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.MongoId;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Builder
@Document
@NoArgsConstructor(access = PROTECTED)
@AllArgsConstructor(access = PRIVATE)
@CompoundIndexes(
    value = @CompoundIndex(unique = true, name = "email_1_provider_1", def = "email_1_provider_1"))
@Getter
public class User extends BaseTimeDocument implements UserDetails {
  @MongoId private ObjectId id;

  @Field("name")
  @NotBlank(message = "이름은 필수 입력값입니다")
  private String name;

  @Field("email")
  @NotBlank(message = "이메일은 필수 입력값입니다")
  @Email(message = "올바른 이메일 형식이 아닙니다")
  private String email;

  @Field("profile_image_url")
  @NotBlank(message = "프로필 이미지 URL은 필수 입력값입니다")
  private String profileImageUrl;

  @Field("provider")
  @NotNull(message = "인증 제공자는 필수 입력값입니다") private OAuthProviderType provider;

  @Field("external_id")
  private String externalId;

  public static User save(AuthAttributes authAttributes) {
    return User.builder()
        .email(authAttributes.getEmail())
        .provider(authAttributes.getProvider())
        .externalId(authAttributes.getExternalId())
        .name(authAttributes.getName())
        .profileImageUrl(authAttributes.getProfileImageUrl())
        .build();
  }

  public static User saveWithDeviceToken(String deviceToken) {
    return User.builder()
            .email("test@gmail.com")
            .provider(OAuthProviderType.GOOGLE)
            .externalId(deviceToken)
            .name("테스트계정")
            .profileImageUrl("https://www.google.com/url?sa=i&url=https%3A%2F%2Fwikis.krsocsci.org%2Findex.php%3Ftitle%3D%25ED%258C%258C%25EC%259D%25BC%3A%25EA%25B8%25B0%25EB%25B3%25B8_%25ED%2594%2584%25EB%25A1%259C%25ED%2595%2584.png&psig=AOvVaw06ka-YwnfJKg9_Tll9Mai8&ust=1754222261665000&source=images&cd=vfe&opi=89978449&ved=0CBUQjRxqFwoTCIDzwaiJ7I4DFQAAAAAdAAAAABAE")
            .build();
  }

  public boolean hasDifferentProviderWithEmail(String email, String externalId) {
    return Objects.equals(this.email, email) && !Objects.equals(this.externalId, externalId);
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of();
  }

  @Override
  public String getPassword() {
    return "";
  }

  @Override
  public String getUsername() {
    return id.toString();
  }
}
