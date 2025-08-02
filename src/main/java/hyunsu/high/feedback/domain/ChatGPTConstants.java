package hyunsu.high.feedback.domain;

import static lombok.AccessLevel.PROTECTED;

import hyunsu.high.common.domain.BaseTimeDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Document
@Getter
@Builder
@NoArgsConstructor(access = PROTECTED)
@AllArgsConstructor
public class ChatGPTConstants extends BaseTimeDocument {

  @MongoId private ObjectId id;

  @Field("filtering_prompt")
  private String filteringPrompt;

  @Field("filtering_schema")
  private String filteringSchema;
}
