package harshal.temkar.multidb.profile.mapper;

import harshal.temkar.multidb.profile.dto.RoleRequest;
import harshal.temkar.multidb.profile.dto.RoleResponse;
import harshal.temkar.multidb.profile.entity.RoleEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/** MapStruct mapper for {@link RoleEntity}. */
@Mapper
public interface RoleMapper {

    RoleEntity toEntity(RoleRequest request);

    RoleResponse toResponse(RoleEntity entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(RoleRequest request, @MappingTarget RoleEntity entity);
}
