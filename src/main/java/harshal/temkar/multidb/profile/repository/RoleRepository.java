package harshal.temkar.multidb.profile.repository;

import harshal.temkar.multidb.profile.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Spring Data JPA repository for {@link RoleEntity} (profile DB). */
@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, Long> { }
