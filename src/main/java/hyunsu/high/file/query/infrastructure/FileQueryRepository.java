package hyunsu.high.file.query.infrastructure;

import hyunsu.high.file.domain.FileDocument;
import java.util.List;
import org.bson.types.ObjectId;

public interface FileQueryRepository {
  List<FileDocument> findAllByIds(List<ObjectId> idList);
}
