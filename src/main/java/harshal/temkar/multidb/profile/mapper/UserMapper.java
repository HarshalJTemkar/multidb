package harshal.temkar.multidb.profile.mapper;

import harshal.temkar.multidb.profile.dto.UserRequest;
import harshal.temkar.multidb.profile.dto.UserResponse;
import harshal.temkar.multidb.profile.entity.UserEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * MapStruct mapper that converts between {@link UserEntity} and its DTOs.
 * Spring component-model is enabled globally via the compiler args in pom.xml.
 */
@Mapper
public interface UserMapper {

    /** Convert a {@link UserRequest} into a brand-new {@link UserEntity}. */
    UserEntity toEntity(UserRequest request);

    /** Convert a persisted {@link UserEntity} into the API response DTO. */
    UserResponse toResponse(UserEntity entity);

    /**
     * In-place merge of a {@link UserRequest} into an existing entity (PUT).
     * Null fields in the request are ignored so partial updates are safe.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(UserRequest request, @MappingTarget UserEntity entity);
}
