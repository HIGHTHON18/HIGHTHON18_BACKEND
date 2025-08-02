package hyunsu.high.feedback.query.application;

import hyunsu.high.feedback.domain.ChatGPTConstants;
import hyunsu.high.feedback.query.application.exception.ChatGPTConstantNotFoundException;
import hyunsu.high.feedback.query.infrastructure.ChatGPTConstantsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatGPTConstantsProvider {

  private final ChatGPTConstantsRepository chatGPTConstantsRepository;

  public ChatGPTConstants getConstants() {
    return chatGPTConstantsRepository
        .findTopByOrderByCreatedAtDesc()
        .orElseThrow(ChatGPTConstantNotFoundException::new);
  }

  public String getFilteringPrompt() {
    return getConstants().getFilteringPrompt();
  }

  public String getFilteringSchema() {
    return getConstants().getFilteringSchema();
  }
}
