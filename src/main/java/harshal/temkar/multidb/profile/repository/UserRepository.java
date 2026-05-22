package harshal.temkar.multidb.profile.repository;

import harshal.temkar.multidb.profile.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Spring Data JPA repository for {@link UserEntity} (profile DB). */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> { }
