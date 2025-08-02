package hyunsu.high.file.query.infrastructure;

import hyunsu.high.file.domain.FileDocument;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FileQueryMongoRepository extends MongoRepository<FileDocument, ObjectId> {
  Iterable<ObjectId> id(ObjectId id);
}
