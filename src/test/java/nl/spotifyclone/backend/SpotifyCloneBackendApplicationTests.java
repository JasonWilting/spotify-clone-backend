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
		String libraryId = UUID.randomUUID().toString();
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
			mvc.perform(put("/api/liked-tracks/" + spotifyId).header("X-Library-Id", libraryId))
					.andExpect(status().isNoContent());
		}

		mvc.perform(get("/api/liked-tracks").header("X-Library-Id", libraryId))
				.andExpect(status().isOk()).andExpect(content().json("[\"" + spotifyId + "\"]"));
		mvc.perform(get("/api/liked-tracks").header("X-Library-Id", UUID.randomUUID()))
				.andExpect(status().isOk()).andExpect(content().json("[]"));
		mvc.perform(get("/api/liked-tracks")).andExpect(status().isBadRequest());
		mvc.perform(get("/api/tracks/" + spotifyId)).andExpect(status().isOk()).andExpect(content().json(result));
	}

	@Test
	void unlikesOnlyInTheRequestedLibraryAndAllowsLikingAgain() throws Exception {
		var mvc = MockMvcBuilders.webAppContextSetup(context).build();
		String spotifyId = "11dFghVXANMlKmJXsNCbNl";
		String path = "/api/liked-tracks/" + spotifyId;
		String libraryId = UUID.randomUUID().toString();
		String otherLibraryId = UUID.randomUUID().toString();
		String savedTracks = "[\"" + spotifyId + "\"]";

		for (String id : new String[]{libraryId, otherLibraryId}) {
			mvc.perform(put(path).header("X-Library-Id", id)).andExpect(status().isNoContent());
		}

		mvc.perform(options(path)
						.header("Origin", "http://localhost:3000")
						.header("Access-Control-Request-Method", "DELETE")
						.header("Access-Control-Request-Headers", "X-Library-Id"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
		mvc.perform(delete(path)).andExpect(status().isBadRequest());
		for (int attempt = 0; attempt < 2; attempt++) {
			mvc.perform(delete(path).header("X-Library-Id", libraryId)).andExpect(status().isNoContent());
		}

		mvc.perform(get("/api/liked-tracks").header("X-Library-Id", libraryId))
				.andExpect(status().isOk()).andExpect(content().json("[]"));
		mvc.perform(get("/api/liked-tracks").header("X-Library-Id", otherLibraryId))
				.andExpect(status().isOk()).andExpect(content().json(savedTracks));

		mvc.perform(put(path).header("X-Library-Id", libraryId)).andExpect(status().isNoContent());
		mvc.perform(get("/api/liked-tracks").header("X-Library-Id", libraryId))
				.andExpect(status().isOk()).andExpect(content().json(savedTracks));
	}

}
