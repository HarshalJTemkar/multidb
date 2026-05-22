package harshal.temkar.multidb.profile.service;

import harshal.temkar.multidb.common.constants.AppConstants;
import harshal.temkar.multidb.common.exception.ResourceNotFoundException;
import harshal.temkar.multidb.profile.dto.RoleRequest;
import harshal.temkar.multidb.profile.dto.RoleResponse;
import harshal.temkar.multidb.profile.entity.RoleEntity;
import harshal.temkar.multidb.profile.mapper.RoleMapper;
import harshal.temkar.multidb.profile.repository.RoleRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CRUD service for {@link RoleEntity}. */
@Service
@RequiredArgsConstructor
@Transactional(transactionManager = AppConstants.PROFILE_TX)
public class RoleService {

    private final RoleRepository repository;
    private final RoleMapper mapper;

    /** Persist a new role. */
    public RoleResponse create(RoleRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    /** Read all roles. */
    @Transactional(readOnly = true, transactionManager = AppConstants.PROFILE_TX)
    public List<RoleResponse> findAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    /** Read a single role by id. */
    @Transactional(readOnly = true, transactionManager = AppConstants.PROFILE_TX)
    public RoleResponse findById(Long id) {
        return mapper.toResponse(loadOrThrow(id));
    }

    /** Partial-update a role. */
    public RoleResponse update(Long id, RoleRequest request) {
        RoleEntity entity = loadOrThrow(id);
        mapper.update(request, entity);
        return mapper.toResponse(repository.save(entity));
    }

    /** Delete a role by id. */
    public void delete(Long id) {
        repository.delete(loadOrThrow(id));
    }

    private RoleEntity loadOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of(AppConstants.ERR_ROLE_NOT_FOUND, id));
    }
}
