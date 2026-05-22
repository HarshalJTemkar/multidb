package harshal.temkar.multidb.document.mapper;

import harshal.temkar.multidb.document.dto.DocumentRequest;
import harshal.temkar.multidb.document.dto.DocumentResponse;
import harshal.temkar.multidb.document.entity.DocumentEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/** MapStruct mapper for {@link DocumentEntity}. */
@Mapper
public interface DocumentMapper {

    DocumentEntity toEntity(DocumentRequest request);

    DocumentResponse toResponse(DocumentEntity entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(DocumentRequest request, @MappingTarget DocumentEntity entity);
}
