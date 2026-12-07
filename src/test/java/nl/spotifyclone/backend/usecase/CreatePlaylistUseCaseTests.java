package nl.spotifyclone.backend.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import nl.spotifyclone.backend.model.Playlist;
import nl.spotifyclone.backend.repository.PlaylistRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class CreatePlaylistUseCaseTests {
    private final PlaylistRepository playlists = mock(PlaylistRepository.class);
    private final CreatePlaylistUseCase useCase = new CreatePlaylistUseCase(playlists);

    @Test
    void requiresAnAuthenticatedOwnerBeforeWriting() {
        var exception = assertThrows(ResponseStatusException.class,
                () -> useCase.execute(null, "School"));
        assertThat(exception.getStatusCode().value()).isEqualTo(401);
        verifyNoInteractions(playlists);
    }

    @Test
    void rejectsInvalidNamesBeforeWriting() {
        for (String name : new String[]{null, "", "  ", "x".repeat(256)}) {
            var exception = assertThrows(ResponseStatusException.class,
                    () -> useCase.execute(42L, name));
            assertThat(exception.getStatusCode().value()).isEqualTo(400);
        }
        verifyNoInteractions(playlists);
    }

    @Test
    void stripsWhitespaceAndPersistsTheOwner() {
        when(playlists.saveAndFlush(any(Playlist.class))).thenAnswer(call -> call.getArgument(0));
        Playlist result = useCase.execute(42L, "  School  ");
        assertThat(result.getName()).isEqualTo("School");
        assertThat(result.getUserId()).isEqualTo(42L);
    }
}
