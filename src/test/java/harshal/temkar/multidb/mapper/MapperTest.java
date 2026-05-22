package harshal.temkar.multidb.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import harshal.temkar.multidb.common.enums.DocumentType;
import harshal.temkar.multidb.common.enums.RoleType;
import harshal.temkar.multidb.document.dto.DocumentRequest;
import harshal.temkar.multidb.document.entity.DocumentEntity;
import harshal.temkar.multidb.document.mapper.DocumentMapper;
import harshal.temkar.multidb.profile.dto.RoleRequest;
import harshal.temkar.multidb.profile.dto.UserRequest;
import harshal.temkar.multidb.profile.entity.RoleEntity;
import harshal.temkar.multidb.profile.entity.UserEntity;
import harshal.temkar.multidb.profile.mapper.RoleMapper;
import harshal.temkar.multidb.profile.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

/**
 * Direct unit tests on the generated MapStruct implementations. These
 * exercise the toEntity / toResponse / update branches without Spring.
 */
class MapperTest {

    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);
    private final RoleMapper roleMapper = Mappers.getMapper(RoleMapper.class);
    private final DocumentMapper documentMapper = Mappers.getMapper(DocumentMapper.class);

    @Test
    void userMapper_roundTrip() {
        UserRequest req = new UserRequest("u", "u@x.com", "U", 1L);
        UserEntity entity = userMapper.toEntity(req);
        assertThat(entity.getUsername()).isEqualTo("u");

        entity.setId(7L);
        var resp = userMapper.toResponse(entity);
        assertThat(resp.id()).isEqualTo(7L);

        userMapper.update(new UserRequest("u2", "u2@x.com", null, null), entity);
        assertThat(entity.getUsername()).isEqualTo("u2");
        // null fullName should be ignored by the partial-update mapping
        assertThat(entity.getFullName()).isEqualTo("U");
    }

    @Test
    void roleMapper_roundTrip() {
        RoleRequest req = new RoleRequest(RoleType.ADMIN, "desc");
        RoleEntity entity = roleMapper.toEntity(req);
        assertThat(entity.getName()).isEqualTo(RoleType.ADMIN);

        entity.setId(2L);
        assertThat(roleMapper.toResponse(entity).id()).isEqualTo(2L);

        roleMapper.update(new RoleRequest(RoleType.GUEST, null), entity);
        assertThat(entity.getName()).isEqualTo(RoleType.GUEST);
        assertThat(entity.getDescription()).isEqualTo("desc");
    }

    @Test
    void documentMapper_roundTrip() {
        DocumentRequest req = new DocumentRequest("t", "d", DocumentType.PDF, "s://x");
        DocumentEntity entity = documentMapper.toEntity(req);
        assertThat(entity.getType()).isEqualTo(DocumentType.PDF);

        entity.setId(9L);
        assertThat(documentMapper.toResponse(entity).id()).isEqualTo(9L);

        documentMapper.update(new DocumentRequest("t2", null, null, null), entity);
        assertThat(entity.getTitle()).isEqualTo("t2");
        assertThat(entity.getDescription()).isEqualTo("d");
    }

    /**
     * MapStruct generates explicit {@code null} guards for every mapping
     * method. Passing {@code null} ensures those branches are executed and
     * keeps JaCoCo branch coverage high.
     */
    @Test
    void allMappers_handleNullInputs() {
        assertThat(userMapper.toEntity(null)).isNull();
        assertThat(userMapper.toResponse(null)).isNull();
        userMapper.update(null, new UserEntity()); // no-op branch

        assertThat(roleMapper.toEntity(null)).isNull();
        assertThat(roleMapper.toResponse(null)).isNull();
        roleMapper.update(null, new RoleEntity());

        assertThat(documentMapper.toEntity(null)).isNull();
        assertThat(documentMapper.toResponse(null)).isNull();
        documentMapper.update(null, new DocumentEntity());
    }
}
