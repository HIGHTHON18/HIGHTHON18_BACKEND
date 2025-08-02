package hyunsu.high.feedback.command.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import hyunsu.high.common.eventsourcing.dto.GPTFeedbackStatusTopic;
import hyunsu.high.common.eventsourcing.producer.GPTEventProducer;
import hyunsu.high.common.utils.ConvertService;
import hyunsu.high.feedback.command.application.exception.OCRResultNotFoundException;
import hyunsu.high.feedback.command.infrastructure.S3OCRJsonPoller;
import hyunsu.high.feedback.command.presentation.response.StartFeedbackResponse;
import hyunsu.high.feedback.domain.Feedback;
import hyunsu.high.feedback.domain.FeedbackStatus;
import hyunsu.high.feedback.domain.OverallEvaluation;
import hyunsu.high.feedback.domain.ProjectEvaluation;
import hyunsu.high.feedback.query.application.ChatGPTConstantsProvider;
import hyunsu.high.feedback.query.application.FeedbackQueryService;
import hyunsu.high.file.command.application.PresignedUrlGenerator;
import hyunsu.high.user.domain.User;
import hyunsu.high.user.query.domain.UserQueryRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackCommandFacadeService {

  private final AzureService azureService;
  private final PresignedUrlGenerator presignedUrlGenerator;
  private final FeedbackCommandService feedbackCommandService;
  private final FeedbackQueryService feedbackQueryService;
  private final GPTEventProducer gptEventProducer;
  private final ChatGPTConstantsProvider chatGPTConstantsProvider;
  private final S3OCRJsonPoller s3ocrJsonPoller;
  private final UserQueryRepository userQueryRepository;

  private static final String OVERALL_PROMPT =
          """
              당신은 취업준비생 혹은 주니어 개발자의 포트폴리오의 이미지를 읽은 다음 평가하고 피드백 해야합니다. 응답은 한글로 반환해야합니다.
              첫번째로 전체적인 포트폴리오 평가의 요약입니다. 요약은 전체 프로젝트를 읽고 세부 평가를 내려야 합니다.
              그리고 각 항목별로 세부 평가와 점수를 매겨야 합니다. 점수는 100점 만점으로 평가를 하며, 최대한 비판적으로 평가해야 합니다.
              각 항목은 직무 적합성, 논리적 사고력 ,글의 명확성 레이아웃 가독성 입니다.
              각 항목에 대한 평가를 설명할때는 각 이유에 대한 근거가 명확해야 하고,반드시 내가 제공한 데이터를 인용해서 설명해야만 합니다. 그리고 근거의 이유를 설명할때 프로젝트의 이름을 포함해서 설명해야합니다
              각 항목에 대해서 점수 평가를 내릴때
              직무 적합성은 해당 포트폴리오가 개발자에게 얼마나 맞는지입니다. 논리적 사고력 항목은 성 개선 사항에 대해서 얼마나 설득력이 있고 논리적인지 평가합니다.
              글의 명확성은 문장 구성이 이해가 되고 앞뒤가 맞는지 입니다. 레이아웃 가독성은 포트폴로오에서 얼마나 시각적으로 이해가 잘 되고,가독성이 뛰어난지 입니다.
              단점 분석은 프로젝트 내에서 포트폴리오가 어떠한 강점이 있는지 입니다. 평가를 하는데 있어서 불분명 하다면 불분명하다고 대답해도 됩니다.
              
              마지막으로 프로젝트 전체를 평가하며 현재 피드백한 사람의 부족한점을 기반으로 다음으로 어떤 공부를 하면 좋을지 기술스택 기반 로드맵을 작성해 주세요. (x,y 좌표는 왼쪽 위가 0, 0이며 x좌표의 간격은 200 이상, y좌표의 간격은 100이상으로 하세요.)
              """;

  public static final String OverallSchema =
          """
            {
              "type": "object",
              "properties": {
                "summary": {
                  "type": "string",
                  "description": "Overall evaluation summary"
                },
                "jobFit": {
                  "type": "object",
                  "properties": {
                    "score": {
                      "type": "number",
                      "description": "Job fit score"
                    },
                    "review": {
                      "type": "string",
                      "description": "Review of job fit"
                    }
                  },
                  "required": ["score", "review"],
                  "additionalProperties": false
                },
                "logicalThinking": {
                  "type": "object",
                  "properties": {
                    "score": {
                      "type": "number",
                      "description": "Score for logical thinking"
                    },
                    "review": {
                      "type": "string",
                      "description": "Review of logical thinking"
                    }
                  },
                  "required": ["score", "review"],
                  "additionalProperties": false
                },
                "writingClarity": {
                  "type": "object",
                  "properties": {
                    "score": {
                      "type": "number",
                      "description": "Score for writing clarity"
                    },
                    "review": {
                      "type": "string",
                      "description": "Review of writing clarity"
                    }
                  },
                  "required": ["score", "review"],
                  "additionalProperties": false
                },
                "layoutReadability": {
                  "type": "object",
                  "properties": {
                    "score": {
                      "type": "number",
                      "description": "Score for layout readability"
                    },
                    "review": {
                      "type": "string",
                      "description": "Review of layout readability"
                    }
                  },
                  "required": ["score", "review"],
                  "additionalProperties": false
                },
                "strengths": {
                  "type": "array",
                  "description": "List of strengths identified",
                  "items": {
                    "type": "object",
                    "properties": {
                      "title": {
                        "type": "string",
                        "description": "Title of strength"
                      },
                      "content": {
                        "type": "array",
                        "description": "Details about the strength",
                        "items": {
                          "type": "string"
                        }
                      }
                    },
                    "required": ["title", "content"],
                    "additionalProperties": false
                  }
                },
                "improvements": {
                  "type": "array",
                  "description": "List of improvements suggested",
                  "items": {
                    "type": "object",
                    "properties": {
                      "title": {
                        "type": "string",
                        "description": "Title of improvement"
                      },
                      "content": {
                        "type": "array",
                        "description": "Details about the improvement",
                        "items": {
                          "type": "string"
                        }
                      }
                    },
                    "required": ["title", "content"],
                    "additionalProperties": false
                  }
                },
                "roadmap": {
                  "type": "array",
                  "description": "Root-level nodes of the roadmap tree",
                  "items": {
                    "$ref": "#/definitions/RoadmapNode"
                  }
                }
              },
              "required": [
                "summary",
                "jobFit",
                "logicalThinking",
                "writingClarity",
                "layoutReadability",
                "strengths",
                "improvements",
                "roadmap"
              ],
              "additionalProperties": false,
              "definitions": {
                "RoadmapNode": {
                  "type": "object",
                  "properties": {
                    "id": {
                      "type": "integer",
                      "description": "Unique identifier of the node"
                    },
                    "parentId": {
                      "type": ["integer", "null"],
                      "description": "Parent node ID, or null if root"
                    },
                    "title": {
                      "type": "string",
                      "description": "Title of the node"
                    },
                    "content": {
                      "type": "string",
                      "description": "Description content of the node"
                    },
                    "xcoord": {
                      "type": "number",
                      "description": "X coordinate of the node"
                    },
                    "ycoord": {
                      "type": "number",
                      "description": "Y coordinate of the node"
                    },
                    "createdAt": {
                      "type": "string",
                      "format": "date-time",
                      "description": "Node creation time (optional)"
                    },
                    "updatedAt": {
                      "type": "string",
                      "format": "date-time",
                      "description": "Node last update time (optional)"
                    },
                    "children": {
                      "type": "array",
                      "description": "List of child roadmap nodes",
                      "items": {
                        "$ref": "#/definitions/RoadmapNode"
                      }
                    }
                  },
                  "required": [
                    "id",
                    "parentId",
                    "title",
                    "content",
                    "xcoord",
                    "ycoord",
                    "children"
                  ],
                  "additionalProperties": false
                }
              }
            }
          """;

  public static final String PROJECT_PROMPT =
          """
          다음 이미지는 개발자의 포트폴리오입니다. 하나의 포트폴리오에 여러 개의 프로젝트가 포함되어 있을 수 있습니다.
          이미지에서 **프로젝트별로 구분**하여 감지하고, 각 프로젝트에 대해 아래와 같은 형식으로 구조화된 피드백을 JSON 형태로 작성해 주세요.
  
          다음 기준을 따라 주세요:
  
          ---
  
          1. 각 프로젝트마다 다음 정보를 포함해 주세요:
            - `projectName`: 프로젝트 제목
            - `process`: ["개요", "문제정의", "가설", "결과", "회고"] 5단계를 각각 `"GOOD"`, `"SOSO"`, `"BAD"` 중 하나로 평가
            - `processReview`: 위 5단계에 대한 평가 이유를 2~3문장으로 서술
            - `positiveFeedback`: 긍정적인 피드백 항목 3~4개 (각 항목은 `title`, `content` 리스트 형태로 구성)
            - `negativeFeedback`: 개선이 필요한 피드백 항목 3~4개 (각 항목은 `title`, `content` 리스트 형태로 구성)
            - `feedbackPerPage`: 이미지 페이지별 피드백 리스트. 각 항목은 `pageNumber`, `imageUrl`, `contents` 배열 포함 (`type`, `title`, `editPairs` 배열 포함)
            - `projectSummary`: 전체 총평
  
          ---
  
          2. 출력 형식은 다음 JSON 구조를 따라 주세요:
  
          ```json
          {
            "projectEvaluation": [
              {
                "projectName": "",
                "process": ["GOOD", "SOSO", "GOOD", "GOOD", "SOSO"],
                "processReview": "",
                "positiveFeedback": [
                  {
                    "title": "",
                    "content": ["", ""]
                  }
                ],
                "negativeFeedback": [
                  {
                    "title": "",
                    "content": ["", ""]
                  }
                ],
                "feedbackPerPage": [
                  {
                    "pageNumber": "",
                    "imageUrl": "",
                    "contents": [
                      {
                        "type": "TRANSLATION_OR_AWKWARD",
                        "title": "",
                        "editPairs": [
                          {
                            "beforeEdit": "",
                            "afterEdit": ""
                          }
                        ]
                      }
                    ]
                  }
                ],
                "projectSummary": ""
              }
            ]
          }
          ```
  
          3. 예시 (예시는 참고만 해주세요.)
          {
            "projectEvaluation": [
              {
                "projectName": "토스 새소식 프로젝트",
                "process": ["GOOD", "GOOD", "GOOD", "GOOD", "SOSO"],
                "processReview": "전체적으로 문제 정의와 가설 설정이 명확하며, 실험과 결과 분석도 논리적으로 잘 구성되어 있습니다. 다만 회고 부분이 조금 더 구체적이고 깊이 있었으면 좋았겠다는 아쉬움이 있습니다.",
                "positiveFeedback": [
                  {
                    "title": "데이터 기반의 문제 해결 접근",
                    "content": [
                      "리텐션 지표, CTW 분석 등을 통해 실제 사용자 행동을 기반으로 문제를 진단한 점이 매우 인상적임",
                      "문제 정의가 정량 데이터와 사용자 분석을 토대로 명확히 설정되어 신뢰도를 높였음"
                    ]
                  }
                ],
                "negativeFeedback": [
                  {
                    "title": "회고의 깊이 부족",
                    "content": [
                      "회고 항목이 다소 표면적인 내용에 그침",
                      "디자이너로서의 인사이트나 다음 프로젝트에 대한 연결점이 구체적으로 드러나지 않음"
                    ]
                  }
                ],
                "feedbackPerPage": [
                  {
                    "pageNumber": "1",
                    "imageUrl": "https://example.com/page1.png",
                    "contents": [
                      {
                        "type": "TRANSLATION_OR_AWKWARD",
                        "title": "문장 어색함",
                        "editPairs": [
                          {
                            "beforeEdit": "이 프로젝트는 많은 문제를 해결하였다.",
                            "afterEdit": "이 프로젝트는 다양한 문제를 효과적으로 해결했습니다."
                          }
                        ]
                      }
                    ]
                  },
                  {
                    "pageNumber": "2",
                    "imageUrl": "https://example.com/page2.png",
                    "contents": [
                      {
                        "type": "LOGICAL_LEAP",
                        "title": "논리 비약",
                        "editPairs": [
                          {
                            "beforeEdit": "디자인을 바꿨더니 사용자가 만족했다.",
                            "afterEdit": "디자인 변경 후 사용자 만족도 설문에서 긍정 응답률이 20% 증가했다."
                          }
                        ]
                      }
                    ]
                  }
                ],
                "projectSummary": "문제 정의와 가설 설정부터 실험, 결과 분석까지 전체적으로 매우 탄탄한 구성의 프로젝트입니다. 특히 데이터 기반의 설계와 시즌성 전략 활용이 뛰어났으며, 포트폴리오 구성도 깔끔했습니다. 다만 회고와 비교 시각화, 협업 툴 활용 등은 조금 더 보완된다면 훨씬 더 완성도 높은 결과물이 될 것입니다."
              }
            ]
          }
          """;


  public static final String ProjectSchema =
          """
          {
            "type": "object",
            "properties": {
              "projectEvaluation": {
                "type": "array",
                "description": "List of project evaluations.",
                "items": {
                  "type": "object",
                  "properties": {
                    "projectName": {
                      "type": "string",
                      "description": "프로젝트 이름"
                    },
                    "process": {
                      "type": "array",
                      "items": {
                        "type": "string",
                        "description": "각 프로세스별 평가입니다.",
                        "enum": [
                          "BAD",
                          "SOSO",
                          "GOOD"
                        ]
                      },
                      "description": "프로젝트 진행 과정의 단계별 평가"
                    },
                    "processReview": {
                      "type": "string",
                      "description": "프로젝트 진행 과정에 대한 리뷰"
                    },
                    "positiveFeedback": {
                      "type": "array",
                      "items": {
                        "type": "object",
                        "properties": {
                          "title": {
                            "type": "string",
                            "description": "긍정적이고 강점인 피드백 제목"
                          },
                          "content": {
                            "type": "array",
                            "items": {
                              "type": "string",
                              "description": "피드백 세부 내용"
                            },
                            "description": "긍정적이고 강점인 피드백 세부 내용"
                          }
                        },
                        "required": [
                          "title",
                          "content"
                        ],
                        "additionalProperties": false
                      },
                      "description": "프로젝트내에서 강점인 부분"
                    },
                    "negativeFeedback": {
                      "type": "array",
                      "items": {
                        "type": "object",
                        "properties": {
                          "title": {
                            "type": "string",
                            "description": "부정적인 피드백 제목"
                          },
                          "content": {
                            "type": "array",
                            "items": {
                              "type": "string",
                              "description": "피드백 세부 내용"
                            },
                            "description": "개선이 필요한 부분"
                          }
                        },
                        "required": [
                          "title",
                          "content"
                        ],
                        "additionalProperties": false
                      },
                      "description": "개선이 필요한 부분"
                    },
                    "feedbackPerPage": {
                      "type": "array",
                      "description": "페이지별 피드백 리스트",
                      "items": {
                        "type": "object",
                        "properties": {
                          "pageNumber": {
                            "type": "string",
                            "description": "페이지 번호 또는 이미지 파일명"
                          },
                          "imageUrl": {
                            "type": "string",
                            "description": "해당 페이지 이미지의 URL"
                          },
                          "contents": {
                            "type": "array",
                            "description": "페이지에서 추출된 피드백 리스트",
                            "items": {
                              "type": "object",
                              "properties": {
                                "type": {
                                  "type": "string",
                                  "description": "피드백 유형",
                                  "enum": [
                                    "TRANSLATION_OR_AWKWARD",
                                    "LENGTH_OR_READABILITY",
                                    "READABILITY_IMPROVEMENT",
                                    "LOGICAL_LEAP",
                                    "REDUNDANCY_OR_CLARITY"
                                  ]
                                },
                                "title": {
                                  "type": "string",
                                  "description": "피드백 항목 제목"
                                },
                                "editPairs": {
                                  "type": "array",
                                  "description": "수정 전후 표현쌍",
                                  "items": {
                                    "type": "object",
                                    "properties": {
                                      "beforeEdit": {
                                        "type": "string",
                                        "description": "수정 전 문장"
                                      },
                                      "afterEdit": {
                                        "type": "string",
                                        "description": "수정 후 문장"
                                      }
                                    },
                                    "required": [
                                      "beforeEdit",
                                      "afterEdit"
                                    ],
                                    "additionalProperties": false
                                  }
                                }
                              },
                              "required": [
                                "type",
                                "title",
                                "editPairs"
                              ],
                              "additionalProperties": false
                            }
                          }
                        },
                        "required": [
                          "pageNumber",
                          "imageUrl",
                          "contents"
                        ],
                        "additionalProperties": false
                      }
                    },
                    "projectSummary": {
                      "type": "string",
                      "description": "프로젝트 전체 피드백 요약"
                    }
                  },
                  "required": [
                    "projectName",
                    "process",
                    "processReview",
                    "positiveFeedback",
                    "negativeFeedback",
                    "feedbackPerPage",
                    "projectSummary"
                  ],
                  "additionalProperties": false
                }
              }
            },
            "required": [
              "projectEvaluation"
            ],
            "additionalProperties": false
          }
          """;


  // @Transactional
  public void requestEvaluation(final ObjectId feedbackId, final ObjectId fileId) {
    Feedback feedback = feedbackQueryService.getById(feedbackId);
    log.info("피드백 요청 메서드 호출");
    String ocrResult = "";
    try {
      log.info("OCR 결과 요청 file Id: {}", fileId);
      ocrResult = s3ocrJsonPoller.waitForResult(feedback.getFileId().toString(), 30000, 1000);
      log.info("OCR 결과 수신 완료: {}", ocrResult);
    } catch (OCRResultNotFoundException e) {
      log.warn("OCR 결과를 시간 내에 찾을 수 없습니다.");
    }

    List<String> imageUrls = presignedUrlGenerator.generatePresignedUrl(fileId.toString());

    ObjectId userId = feedback.getUserId();
    Optional<User> user = userQueryRepository.findUserById(userId);
    String userName = user.map(User::getName).orElse("디자이너");

    requestOverallEvaluation(imageUrls, feedback, ocrResult, userName);

    try {
      requestProjectEvaluation(imageUrls, feedback, ocrResult);
    } catch (JsonProcessingException e) {
      log.error("프로젝트 평가 중 JSON 파싱 오류 발생", e);
      throw new RuntimeException("프로젝트 평가 중 오류 발생", e);
    }
  }


  public boolean requestPortfolioFiltering(ObjectId fileId) {
    String ocrResult = s3ocrJsonPoller.waitForResult(fileId.toString(), 30000, 1000);
    List<String> imageUrls = presignedUrlGenerator.generatePresignedUrl(fileId.toString());

    String portfolioFilteringPrompt = chatGPTConstantsProvider.getFilteringPrompt();
    String portfolioFilterSchema = chatGPTConstantsProvider.getFilteringSchema();

    log.info("필터링 프롬프트: {}, 스키마: {}", portfolioFilteringPrompt, portfolioFilterSchema);

    return true;
  }

  private void requestProjectEvaluation(
      List<String> imageUrls, Feedback feedback, String ocrResult) throws JsonProcessingException {
    if (feedback.getProjectStatus() == FeedbackStatus.COMPLETE) {
      return;
    }
    try {
      String projectPrompt =
                      PROJECT_PROMPT
                      + "\n\n"
                      + "포트폴리오 각 페이지의 내용(이걸 이용해 페이지 별 피드백을 작성하고 pageNumber 칸에 파일명(ex. 3.png)를 넣어줘:\n"
                      + ocrResult;
      feedbackCommandService.updateProjectStatus(feedback.getId(), FeedbackStatus.IN_PROGRESS);
      String projectJsonSchema = ProjectSchema;
      String projectFeedback =
              azureService.processChat(
                      imageUrls, projectPrompt, projectJsonSchema);
      feedbackCommandService.updateProjectStatus(feedback.getId(), FeedbackStatus.COMPLETE);

      JsonNode projectJsonNode = ConvertService.readTree(projectFeedback, "projectEvaluation");
      feedback.completeProjectEvaluation(
              ConvertService.convertValue(
                      projectJsonNode, new TypeReference<List<ProjectEvaluation>>() {}));
      feedbackCommandService.save(feedback);
    } catch (Exception e) {
      throw new RuntimeException();
    }

  }

  private void requestOverallEvaluation(
      List<String> imageUrls, Feedback feedback, String ocrResult, String userName) {
    if (feedback.getOverallStatus() == FeedbackStatus.COMPLETE) {
      return;
    }
    String overallPrompt =
        OVERALL_PROMPT
            + "\n\n"
            + "포트폴리오 각 페이지의 내용은 다음과 같아:\n"
            + ocrResult
            + "디자이너의 이름(userName)은 다음과 같아:\n"
            + userName;
    feedbackCommandService.updateOverallStatus(feedback.getId(), FeedbackStatus.IN_PROGRESS);
    String overallJsonSchema = OverallSchema;
    String overallFeedback =
        azureService.processChat(
            imageUrls, overallPrompt, overallJsonSchema);

    System.out.println("overallFeedback: " + overallFeedback);
    feedbackCommandService.updateOverallStatus(feedback.getId(), FeedbackStatus.COMPLETE);
    feedback.completeOverallEvaluation(
        ConvertService.readValue(overallFeedback, OverallEvaluation.class));
    feedbackCommandService.save(feedback);
  }

  public StartFeedbackResponse startFeedback(ObjectId userId, ObjectId fileId) {
    ObjectId feedbackId = feedbackCommandService.saveEmpty(userId, fileId);

    GPTFeedbackStatusTopic gptFeedbackStatusTopic =
        GPTFeedbackStatusTopic.of(
            userId, fileId, feedbackId, FeedbackStatus.PENDING, FeedbackStatus.PENDING, 0);
    log.info("topic: {}", gptFeedbackStatusTopic);

    gptEventProducer.produceTopic(gptFeedbackStatusTopic);
    return new StartFeedbackResponse(feedbackId.toString());
  }
}
