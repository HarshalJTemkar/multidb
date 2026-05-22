package harshal.temkar.multidb.profile.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import harshal.temkar.multidb.common.enums.RoleType;
import harshal.temkar.multidb.common.exception.ResourceNotFoundException;
import harshal.temkar.multidb.profile.dto.RoleRequest;
import harshal.temkar.multidb.profile.dto.RoleResponse;
import harshal.temkar.multidb.profile.dto.UserRequest;
import harshal.temkar.multidb.profile.dto.UserResponse;
import harshal.temkar.multidb.profile.entity.RoleEntity;
import harshal.temkar.multidb.profile.entity.UserEntity;
import harshal.temkar.multidb.profile.mapper.RoleMapper;
import harshal.temkar.multidb.profile.mapper.UserMapper;
import harshal.temkar.multidb.profile.repository.RoleRepository;
import harshal.temkar.multidb.profile.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Mockito-based unit tests for profile-module services. */
@ExtendWith(MockitoExtension.class)
class ProfileServicesTest {

    // ============= USER SERVICE ==============================================

    @Mock UserRepository userRepository;
    @Mock UserMapper userMapper;
    @InjectMocks UserService userService;

    private UserEntity sampleUser() {
        return UserEntity.builder().id(1L).username("u").email("u@x.com").fullName("U U").roleId(2L).build();
    }

    private UserResponse sampleUserResponse() {
        return new UserResponse(1L, "u", "u@x.com", "U U", 2L);
    }

    @Test
    void user_create_persistsAndMaps() {
        UserRequest req = new UserRequest("u", "u@x.com", "U U", 2L);
        UserEntity entity = sampleUser();
        when(userMapper.toEntity(req)).thenReturn(entity);
        when(userRepository.save(entity)).thenReturn(entity);
        when(userMapper.toResponse(entity)).thenReturn(sampleUserResponse());

        UserResponse out = userService.create(req);

        assertThat(out.username()).isEqualTo("u");
        verify(userRepository).save(entity);
    }

    @Test
    void user_findAll_returnsMapped() {
        when(userRepository.findAll()).thenReturn(List.of(sampleUser()));
        when(userMapper.toResponse(any())).thenReturn(sampleUserResponse());

        assertThat(userService.findAll()).hasSize(1);
    }

    @Test
    void user_findById_found() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser()));
        when(userMapper.toResponse(any())).thenReturn(sampleUserResponse());

        assertThat(userService.findById(1L).id()).isEqualTo(1L);
    }

    @Test
    void user_findById_missing_throws() {
        when(userRepository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> userService.findById(9L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("9");
    }

    @Test
    void user_update_appliesAndSaves() {
        UserRequest req = new UserRequest("n", "n@x.com", "N N", 3L);
        UserEntity entity = sampleUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(userRepository.save(entity)).thenReturn(entity);
        when(userMapper.toResponse(entity)).thenReturn(sampleUserResponse());

        userService.update(1L, req);

        verify(userMapper).update(req, entity);
        verify(userRepository).save(entity);
    }

    @Test
    void user_delete_invokesRepo() {
        UserEntity entity = sampleUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(entity));
        userService.delete(1L);
        verify(userRepository).delete(entity);
    }

    @Test
    void user_delete_missing_throws() {
        when(userRepository.findById(5L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> userService.delete(5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void user_update_missing_throws() {
        when(userRepository.findById(5L)).thenReturn(Optional.empty());
        UserRequest req = new UserRequest("n", "n@x.com", "N N", 3L);
        assertThatThrownBy(() -> userService.update(5L, req))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ============= ROLE SERVICE ==============================================

    @Mock RoleRepository roleRepository;
    @Mock RoleMapper roleMapper;
    @InjectMocks RoleService roleService;

    private RoleEntity sampleRole() {
        return RoleEntity.builder().id(10L).name(RoleType.ADMIN).description("d").build();
    }
    private RoleResponse sampleRoleResponse() {
        return new RoleResponse(10L, RoleType.ADMIN, "d");
    }

    @Test
    void role_create_findAll_findById_update_delete_all_paths() {
        RoleRequest req = new RoleRequest(RoleType.ADMIN, "d");
        RoleEntity entity = sampleRole();
        when(roleMapper.toEntity(req)).thenReturn(entity);
        when(roleRepository.save(entity)).thenReturn(entity);
        when(roleMapper.toResponse(entity)).thenReturn(sampleRoleResponse());

        assertThat(roleService.create(req).id()).isEqualTo(10L);

        when(roleRepository.findAll()).thenReturn(List.of(entity));
        assertThat(roleService.findAll()).hasSize(1);

        when(roleRepository.findById(10L)).thenReturn(Optional.of(entity));
        assertThat(roleService.findById(10L)).isNotNull();

        roleService.update(10L, req);
        verify(roleMapper).update(req, entity);

        roleService.delete(10L);
        verify(roleRepository).delete(entity);
    }

    @Test
    void role_findById_missing_throws() {
        when(roleRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> roleService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void role_update_missing_throws() {
        when(roleRepository.findById(99L)).thenReturn(Optional.empty());
        RoleRequest req = new RoleRequest(RoleType.GUEST, "x");
        assertThatThrownBy(() -> roleService.update(99L, req))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void role_delete_missing_throws() {
        when(roleRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> roleService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
