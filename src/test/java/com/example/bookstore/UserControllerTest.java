package com.example.bookstore;

import com.example.bookstore.Entities.AppUser;
import com.example.bookstore.Entities.Role;
import com.example.bookstore.Repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = UserController.class, properties = "app.jwt.secret=test-secret-test-secret-test-secret-123")
@Import(SecurityConfig.class)
class UserControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    UserRepository users;

    private static AppUser user(long id, Role role) {
        AppUser u = new AppUser();
        u.id = id;
        u.email = "u" + id + "@b.com";
        u.role = role;
        return u;
    }

    @Test
    void listUsersAsAdmin() throws Exception {
        when(users.findAll()).thenReturn(List.of(user(1, Role.USER)));

        mvc.perform(get("/api/users").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("u1@b.com"));
    }

    @Test
    void listUsersAsUserReturns403() throws Exception {
        mvc.perform(get("/api/users").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void changeRoleAsAdmin() throws Exception {
        AppUser u = user(1, Role.USER);
        when(users.findById(1L)).thenReturn(Optional.of(u));
        when(users.save(any(AppUser.class))).thenReturn(u);

        mvc.perform(put("/api/users/1/role").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"role":"ADMIN"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }
}
