package nl.spotifyclone.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import nl.spotifyclone.backend.client.SpotifyClient;
import nl.spotifyclone.backend.model.Playlist;
import nl.spotifyclone.backend.repository.PlaylistRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:spotify-clone-test",
		"spring.jpa.hibernate.ddl-auto=create-drop"
})
class SpotifyCloneBackendApplicationTests {
    private org.springframework.mock.web.MockHttpSession session() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        String email = UUID.randomUUID() + "@example.com";
        var result = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/auth/register")
                .contentType("application/json")
                .content("{\"username\":\"Listener\",\"email\":\"" + email + "\",\"password\":\"Password123\"}"))
                .andExpect(status().isCreated()).andReturn();
        return (org.springframework.mock.web.MockHttpSession) result.getRequest().getSession(false);
    }
	@Autowired
	private PlaylistRepository playlists;

	@Autowired
	private WebApplicationContext context;

	@MockitoBean
	private SpotifyClient spotify;

	@Test
	void savesAndReadsPlaylist() {
		Playlist saved = playlists.saveAndFlush(new Playlist("Schoolproject"));

		assertThat(saved.getId()).isNotNull();
		assertThat(playlists.findById(saved.getId()))
				.get()
				.extracting(Playlist::getName)
				.isEqualTo("Schoolproject");
	}

	@Test
	void savesSearchResultOnceAndListsItOnlyInItsBrowserLibrary() throws Exception {
		var mvc = MockMvcBuilders.webAppContextSetup(context).build();
		String spotifyId = "11dFghVXANMlKmJXsNCbNl";
		var librarySession = session();
		String result = """
				{"id":"%s","name":"Cut To The Feeling","artists":[{"name":"Carly Rae Jepsen"}]}
				""".formatted(spotifyId);
		String searchResults = "{\"tracks\":{\"items\":[" + result + "]}}";
		when(spotify.searchTracks("Cut To The Feeling")).thenReturn(searchResults);
		when(spotify.searchTracks("Carly Rae Jepsen")).thenReturn(searchResults);
		when(spotify.getTrack(spotifyId)).thenReturn(result);

		for (String query : new String[]{"Cut To The Feeling", "Carly Rae Jepsen"}) {
			mvc.perform(get("/api/tracks/search").param("q", query))
					.andExpect(status().isOk()).andExpect(content().json(searchResults));
		}

		mvc.perform(options("/api/liked-tracks/" + spotifyId)
						.header("Origin", "http://localhost:3000")
						.header("Access-Control-Request-Method", "PUT")
						.header("Access-Control-Request-Headers", "X-Library-Id"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));

		for (int attempt = 0; attempt < 2; attempt++) {
			mvc.perform(put("/api/liked-tracks/" + spotifyId).session(librarySession))
					.andExpect(status().isNoContent());
		}

		mvc.perform(get("/api/liked-tracks").session(librarySession))
				.andExpect(status().isOk()).andExpect(content().json("[\"" + spotifyId + "\"]"));
		mvc.perform(get("/api/liked-tracks").session(session()))
				.andExpect(status().isOk()).andExpect(content().json("[]"));
		mvc.perform(get("/api/liked-tracks")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/tracks/" + spotifyId)).andExpect(status().isOk()).andExpect(content().json(result));
	}

	@Test
	void unlikesOnlyInTheRequestedLibraryAndAllowsLikingAgain() throws Exception {
		var mvc = MockMvcBuilders.webAppContextSetup(context).build();
		String spotifyId = "11dFghVXANMlKmJXsNCbNl";
		String path = "/api/liked-tracks/" + spotifyId;
		var librarySession = session();
		var otherSession = session();
		String savedTracks = "[\"" + spotifyId + "\"]";

		for (var currentSession : new org.springframework.mock.web.MockHttpSession[]{librarySession, otherSession}) {
			mvc.perform(put(path).session(currentSession)).andExpect(status().isNoContent());
		}

		mvc.perform(options(path)
						.header("Origin", "http://localhost:3000")
						.header("Access-Control-Request-Method", "DELETE")
						.header("Access-Control-Request-Headers", "X-Library-Id"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
		mvc.perform(delete(path)).andExpect(status().isUnauthorized());
		for (int attempt = 0; attempt < 2; attempt++) {
			mvc.perform(delete(path).session(librarySession)).andExpect(status().isNoContent());
		}

		mvc.perform(get("/api/liked-tracks").session(librarySession))
				.andExpect(status().isOk()).andExpect(content().json("[]"));
		mvc.perform(get("/api/liked-tracks").session(otherSession))
				.andExpect(status().isOk()).andExpect(content().json(savedTracks));

		mvc.perform(put(path).session(librarySession)).andExpect(status().isNoContent());
		mvc.perform(get("/api/liked-tracks").session(librarySession))
				.andExpect(status().isOk()).andExpect(content().json(savedTracks));
	}

}
