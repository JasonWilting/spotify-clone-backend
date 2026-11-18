package nl.spotifyclone.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import nl.spotifyclone.backend.repository.AppUserRepository;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:auth-test",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class AuthTests {
    @Autowired WebApplicationContext context;
    @Autowired AppUserRepository users;

    @Test
    void registersHashesPasswordsLogsInAndInvalidatesSession() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        String body = """
                {"username":"Jason","email":"Jason@Example.com","password":"Password123"}
                """;
        var registered = mvc.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("Jason"))
                .andExpect(jsonPath("$.email").value("jason@example.com"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist()).andReturn();
        assertThat(users.findByEmail("jason@example.com").orElseThrow().getPasswordHash())
                .isNotEqualTo("Password123");
        var session = (MockHttpSession) registered.getRequest().getSession(false);
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk());
        mvc.perform(put("/api/liked-tracks/11dFghVXANMlKmJXsNCbNl").session(session))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/login").contentType("application/json")
                .content("{\"email\":\"jason@example.com\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
        var loggedIn = mvc.perform(post("/api/auth/login").contentType("application/json").content(body))
                .andExpect(status().isOk()).andReturn();
        var loginSession = (MockHttpSession) loggedIn.getRequest().getSession(false);
        mvc.perform(get("/api/liked-tracks").session(loginSession))
                .andExpect(status().isOk()).andExpect(content().json("[\"11dFghVXANMlKmJXsNCbNl\"]"));
        mvc.perform(post("/api/auth/logout").session(loginSession)).andExpect(status().isNoContent());
        assertThat(loginSession.isInvalid()).isTrue();
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void validatesPasswordAndRejectsForeignOrigins() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        for (String password : new String[]{"Short1", "password123", "Passwordonly"}) {
            mvc.perform(post("/api/auth/register").contentType("application/json")
                    .content("{\"username\":\"Jason\",\"email\":\"test@example.com\",\"password\":\"" + password + "\"}"))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(post("/api/auth/logout").header("Origin", "https://other.example"))
                .andExpect(status().isForbidden());
        mvc.perform(options("/api/auth/login").header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }
}
