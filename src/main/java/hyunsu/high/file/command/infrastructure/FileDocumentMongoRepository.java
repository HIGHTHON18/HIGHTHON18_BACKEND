package hyunsu.high.file.command.infrastructure;

import hyunsu.high.file.domain.FileDocument;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FileDocumentMongoRepository extends MongoRepository<FileDocument, ObjectId> {
  Optional<FileDocument> findById(ObjectId id);
}
