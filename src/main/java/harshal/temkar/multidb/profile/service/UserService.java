package harshal.temkar.multidb.profile.service;

import harshal.temkar.multidb.common.constants.AppConstants;
import harshal.temkar.multidb.common.exception.ResourceNotFoundException;
import harshal.temkar.multidb.profile.dto.UserRequest;
import harshal.temkar.multidb.profile.dto.UserResponse;
import harshal.temkar.multidb.profile.entity.UserEntity;
import harshal.temkar.multidb.profile.mapper.UserMapper;
import harshal.temkar.multidb.profile.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service that orchestrates CRUD on {@link UserEntity}. The
 * {@code transactionManager} qualifier ensures these operations run inside
 * the <b>profile</b> DB's transactional boundary.
 */
@Service
@RequiredArgsConstructor
@Transactional(transactionManager = AppConstants.PROFILE_TX)
public class UserService {

    private final UserRepository repository;
    private final UserMapper mapper;

    /**
     * Create a new user.
     *
     * @param request validated user payload
     * @return the freshly persisted entity exposed as a DTO
     */
    public UserResponse create(UserRequest request) {
        UserEntity entity = mapper.toEntity(request);
        return mapper.toResponse(repository.save(entity));
    }

    /** Return all users in the profile DB. */
    @Transactional(readOnly = true, transactionManager = AppConstants.PROFILE_TX)
    public List<UserResponse> findAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    /**
     * Fetch a user by primary key.
     *
     * @throws ResourceNotFoundException if no user exists for the given id
     */
    @Transactional(readOnly = true, transactionManager = AppConstants.PROFILE_TX)
    public UserResponse findById(Long id) {
        return mapper.toResponse(loadOrThrow(id));
    }

    /** Update an existing user using {@link UserMapper#update}. */
    public UserResponse update(Long id, UserRequest request) {
        UserEntity entity = loadOrThrow(id);
        mapper.update(request, entity);
        return mapper.toResponse(repository.save(entity));
    }

    /** Delete a user by id. */
    public void delete(Long id) {
        UserEntity entity = loadOrThrow(id);
        repository.delete(entity);
    }

    /** Internal helper: find an entity or raise a 404. */
    private UserEntity loadOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of(AppConstants.ERR_USER_NOT_FOUND, id));
    }
}
