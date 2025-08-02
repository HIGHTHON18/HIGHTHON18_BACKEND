package hyunsu.high.file.command.infrastructure;

import hyunsu.high.file.domain.FileDocument;
import java.util.Optional;
import org.bson.types.ObjectId;

public interface FileDocumentRepository {
  FileDocument save(FileDocument fileDocument);

  Optional<FileDocument> findById(ObjectId fileId);
}
