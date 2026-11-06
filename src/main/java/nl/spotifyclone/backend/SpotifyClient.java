package nl.spotifyclone.backend;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
class SpotifyClient {
    private final RestClient accounts;
    private final RestClient catalog;
    private final String clientId;
    private final String clientSecret;
    private String accessToken;
    private Instant refreshAt = Instant.EPOCH;

    SpotifyClient(@Value("${spotify.client-id}") String clientId,
                  @Value("${spotify.client-secret}") String clientSecret) {
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        accounts = RestClient.builder().requestFactory(requestFactory)
                .baseUrl("https://accounts.spotify.com").build();
        catalog = RestClient.builder().requestFactory(requestFactory)
                .baseUrl("https://api.spotify.com").build();
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    String searchTracks(String query) {
        try {
            return catalog.get()
                    .uri("/v1/search?type=track&limit=10&market=NL&q={query}", query)
                    .headers(headers -> headers.setBearerAuth(token()))
                    .retrieve()
                    .requiredBody(String.class);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Spotify kon de zoekopdracht niet verwerken", exception);
        }
    }

    private synchronized String token() {
        if (Instant.now().isBefore(refreshAt)) {
            return accessToken;
        }
        if (clientId.isBlank() || clientSecret.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Spotify-inloggegevens ontbreken op de server");
        }

        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "client_credentials");
        Instant requestedAt = Instant.now();
        TokenResponse response = accounts.post()
                .uri("/api/token")
                .headers(headers -> headers.setBasicAuth(clientId, clientSecret))
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .requiredBody(TokenResponse.class);
        if (response.access_token() == null || response.access_token().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Spotify heeft geen toegangstoken teruggegeven");
        }
        accessToken = response.access_token();
        refreshAt = requestedAt.plusSeconds(Math.max(0, response.expires_in() - 30));
        return accessToken;
    }

    private record TokenResponse(String access_token, long expires_in) {
    }
}
