package hyunsu.high.feedback.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoadmapNode {
    @Field("id")
    private Integer id; // key 설정용 id

    @Field("parent_id")
    private Integer parentId; // 부모 노드 id (null 가능)

    @Field("title")
    private String title; // 노드 제목

    @Field("content")
    private String content; // 노드 설명

    @Field("x_coord")
    private Integer xcoord; // x 좌표

    @Field("y_coord")
    private Integer ycoord; // y 좌표

    @Field("created_at")
    private LocalDateTime createdAt; // 생성 시간 (선택 사항)

    @Field("updated_at")
    private LocalDateTime updatedAt; // 수정 시간 (선택 사항)

    @Field("children")
    private List<RoadmapNode> children; // 자식 노드 리스트
}