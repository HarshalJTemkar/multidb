package harshal.temkar.multidb.profile.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import harshal.temkar.multidb.common.enums.RoleType;
import harshal.temkar.multidb.common.exception.GlobalExceptionHandler;
import harshal.temkar.multidb.common.exception.ResourceNotFoundException;
import harshal.temkar.multidb.profile.dto.RoleRequest;
import harshal.temkar.multidb.profile.dto.RoleResponse;
import harshal.temkar.multidb.profile.dto.UserRequest;
import harshal.temkar.multidb.profile.dto.UserResponse;
import harshal.temkar.multidb.profile.service.RoleService;
import harshal.temkar.multidb.profile.service.UserService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Web-layer slice tests for the profile module + global handler. */
@WebMvcTest(controllers = { UserController.class, RoleController.class })
@Import(GlobalExceptionHandler.class)
class ProfileControllersTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @MockBean UserService userService;
    @MockBean RoleService roleService;

    @Test
    void user_endpoints_coverAllCrudAndErrors() throws Exception {
        UserRequest req = new UserRequest("alice", "a@x.com", "Alice", 1L);
        UserResponse res = new UserResponse(1L, "alice", "a@x.com", "Alice", 1L);

        when(userService.create(any())).thenReturn(res);
        when(userService.findAll()).thenReturn(List.of(res));
        when(userService.findById(1L)).thenReturn(res);
        when(userService.update(eq(1L), any())).thenReturn(res);

        mvc.perform(post("/api/v1/profile/users")
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.username").value("alice"));

        mvc.perform(get("/api/v1/profile/users")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/profile/users/1")).andExpect(status().isOk());

        mvc.perform(put("/api/v1/profile/users/1")
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(req)))
                .andExpect(status().isOk());

        mvc.perform(delete("/api/v1/profile/users/1")).andExpect(status().isOk());

        // -- validation error path --
        UserRequest bad = new UserRequest("", "not-an-email", null, null);
        mvc.perform(post("/api/v1/profile/users")
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(bad)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // -- not-found path --
        when(userService.findById(99L)).thenThrow(ResourceNotFoundException.of("User not found with id: %d", 99L));
        mvc.perform(get("/api/v1/profile/users/99")).andExpect(status().isNotFound());

        // -- generic 500 path --
        doThrow(new IllegalStateException("boom")).when(userService).delete(2L);
        mvc.perform(delete("/api/v1/profile/users/2")).andExpect(status().isInternalServerError());
    }

    @Test
    void role_endpoints_coverAllCrud() throws Exception {
        RoleRequest req = new RoleRequest(RoleType.ADMIN, "d");
        RoleResponse res = new RoleResponse(1L, RoleType.ADMIN, "d");

        when(roleService.create(any())).thenReturn(res);
        when(roleService.findAll()).thenReturn(List.of(res));
        when(roleService.findById(1L)).thenReturn(res);
        when(roleService.update(eq(1L), any())).thenReturn(res);

        mvc.perform(post("/api/v1/profile/roles")
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(req)))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/v1/profile/roles")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/profile/roles/1")).andExpect(status().isOk());
        mvc.perform(put("/api/v1/profile/roles/1")
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(req)))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/v1/profile/roles/1")).andExpect(status().isOk());
    }
}
