package dev.vlaship.backoffice.it;

import dev.vlaship.backoffice.domain.User;
import dev.vlaship.backoffice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthApiTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void signup_createsUser() throws Exception {
        mockMvc.perform(post("/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"testuser","password":"password"}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void login_returnsToken() throws Exception {
        userRepository.save(User.builder()
                .name("testuser")
                .password(new BCryptPasswordEncoder().encode("password"))
                .build());

        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"testuser","password":"password"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }
}
