package com.kaloyan.animalpictures.service;

import com.kaloyan.animalpictures.model.AnimalType;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Calls the external animal APIs. Kept separate so tests can replace it with a mock
 *  and never depend on third-party services being up. */
@Component
public class PictureFetcher {

    private final RestClient restClient;

    public PictureFetcher(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5_000);
        factory.setReadTimeout(10_000);
        this.restClient = builder.requestFactory(factory).build();
    }

    public FetchedPicture fetch(AnimalType animal) {
        String url = animal.randomPictureUrl();
        ResponseEntity<byte[]> response = restClient.get()
                .uri(url)
                .accept(MediaType.IMAGE_JPEG, MediaType.IMAGE_PNG, MediaType.ALL)
                .retrieve()
                .toEntity(byte[].class);

        byte[] body = response.getBody();
        if (body == null || body.length == 0) {
            throw new PictureFetchException("Empty response from " + url);
        }
        MediaType type = response.getHeaders().getContentType();
        String contentType = (type != null) ? type.toString() : MediaType.IMAGE_JPEG_VALUE;
        return new FetchedPicture(body, contentType, url);
    }

    public record FetchedPicture(byte[] data, String contentType, String sourceUrl) {}
}
