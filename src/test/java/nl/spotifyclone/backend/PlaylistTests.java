package nl.spotifyclone.backend;

import java.util.UUID;
import nl.spotifyclone.backend.repository.PlaylistRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:playlist-test",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class PlaylistTests {
    @Autowired WebApplicationContext context;
    @Autowired PlaylistRepository playlists;

    private MockHttpSession register(MockMvc mvc) throws Exception {
        return (MockHttpSession) mvc.perform(post("/api/auth/register").contentType("application/json")
                .content("{\"username\":\"Listener\",\"email\":\"" + UUID.randomUUID()
                        + "@example.com\",\"password\":\"Password123\"}"))
                .andExpect(status().isCreated()).andReturn().getRequest().getSession(false);
    }

    @Test
    void createsPersistsAndListsOnlyOwnPlaylistsNewestFirst() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        var owner = register(mvc);
        var other = register(mvc);
        mvc.perform(get("/api/playlists").session(owner)).andExpect(content().json("[]"));
        mvc.perform(post("/api/playlists").session(owner).contentType("application/json")
                .content("{\"name\":\"  Onderweg  \",\"userId\":999}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Onderweg"))
                .andExpect(jsonPath("$.userId").doesNotExist());
        String longestName = "a".repeat(255);
        mvc.perform(post("/api/playlists").session(owner).contentType("application/json")
                .content("{\"name\":\"" + longestName + "\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/playlists").session(owner)).andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value(longestName))
                .andExpect(jsonPath("$[1].name").value("Onderweg"));
        var stored = playlists.findByUserIdOrderByIdDesc((Long) owner.getAttribute("userId"));
        assertThat(stored).hasSize(2);
        assertThat(stored.get(1).getUserId()).isEqualTo(owner.getAttribute("userId"));
        mvc.perform(get("/api/playlists").session(other)).andExpect(content().json("[]"));
    }

    @Test
    void rejectsInvalidNamesUnauthenticatedRequestsAndForeignOrigins() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        var owner = register(mvc);
        mvc.perform(get("/api/playlists")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/playlists").contentType("application/json").content("{\"name\":\"Test\"}"))
                .andExpect(status().isUnauthorized());
        for (String body : new String[]{"{}", "{\"name\":null}", "{\"name\":\"\"}",
                "{\"name\":\"   \"}", "{\"name\":\"" + "a".repeat(256) + "\"}", "{"}) {
            mvc.perform(post("/api/playlists").session(owner).contentType("application/json").content(body))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(post("/api/playlists").session(owner).header("Origin", "https://other.example")
                .contentType("application/json").content("{\"name\":\"Test\"}"))
                .andExpect(status().isForbidden());
        assertThat(playlists.findByUserIdOrderByIdDesc((Long) owner.getAttribute("userId"))).isEmpty();
        mvc.perform(options("/api/playlists").header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
        var stale = new MockHttpSession();
        stale.setAttribute("userId", Long.MAX_VALUE);
        mvc.perform(get("/api/playlists").session(stale)).andExpect(status().isUnauthorized());
    }
}
