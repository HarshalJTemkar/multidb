package harshal.temkar.multidb.document.repository;

import harshal.temkar.multidb.document.entity.DocumentEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Spring Data repository for {@link DocumentEntity}. */
@Repository
public interface DocumentRepository extends JpaRepository<DocumentEntity, Long> {

    /** Lookup documents by a list of ids in one query. */
    List<DocumentEntity> findByIdIn(List<Long> ids);
}
