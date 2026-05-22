package harshal.temkar.multidb.integration.repository;

import harshal.temkar.multidb.integration.entity.UserDocumentEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Spring Data repository for {@link UserDocumentEntity}. */
@Repository
public interface UserDocumentRepository extends JpaRepository<UserDocumentEntity, Long> {

    List<UserDocumentEntity> findByUserId(Long userId);

    Optional<UserDocumentEntity> findByUserIdAndDocumentId(Long userId, Long documentId);
}
