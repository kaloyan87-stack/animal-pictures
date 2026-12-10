package com.kaloyan.animalpictures;

import com.kaloyan.animalpictures.model.AnimalType;
import com.kaloyan.animalpictures.repository.AnimalPictureRepository;
import com.kaloyan.animalpictures.service.PictureFetchException;
import com.kaloyan.animalpictures.service.PictureFetcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end tests through the real REST layer and a real (in-memory) H2 database.
 * Only the external animal APIs are mocked, so tests run offline and are repeatable.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
class AnimalPictureControllerTest {

    @Autowired MockMvc mvc;
    @Autowired AnimalPictureRepository repository;
    @MockitoBean PictureFetcher fetcher;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    private void fetcherReturns(byte[] data) {
        when(fetcher.fetch(any(AnimalType.class)))
                .thenReturn(new PictureFetcher.FetchedPicture(data, "image/jpeg", "https://example.test/pic"));
    }

    @Test
    void fetchAndSaveStoresRequestedNumberOfPictures() throws Exception {
        fetcherReturns(new byte[]{1, 2, 3});

        mvc.perform(post("/api/pictures/dog").param("count", "3"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].animal").value("dog"));

        org.junit.jupiter.api.Assertions.assertEquals(3, repository.count());
    }

    @Test
    void latestReturnsMostRecentlySavedImage() throws Exception {
        fetcherReturns(new byte[]{1});
        mvc.perform(post("/api/pictures/bear")).andExpect(status().isCreated());
        fetcherReturns(new byte[]{9, 9});
        mvc.perform(post("/api/pictures/bear")).andExpect(status().isCreated());

        mvc.perform(get("/api/pictures/bear/latest"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"))
                .andExpect(content().bytes(new byte[]{9, 9}));
    }

    @Test
    void imageByIdReturnsThatPicture() throws Exception {
        fetcherReturns(new byte[]{7, 7, 7});
        mvc.perform(post("/api/pictures/cat")).andExpect(status().isCreated());
        Long id = repository.findAll().get(0).getId();

        mvc.perform(get("/api/images/" + id))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"))
                .andExpect(content().bytes(new byte[]{7, 7, 7}));
    }

    @Test
    void imageByIdReturns404ForUnknownId() throws Exception {
        mvc.perform(get("/api/images/999999")).andExpect(status().isNotFound());
    }

    @Test
    void latestReturns404WhenNothingStored() throws Exception {
        mvc.perform(get("/api/pictures/cat/latest")).andExpect(status().isNotFound());
    }

    @Test
    void unknownAnimalReturns400() throws Exception {
        mvc.perform(post("/api/pictures/unicorn")).andExpect(status().isBadRequest());
    }

    @Test
    void countOutOfRangeReturns400() throws Exception {
        mvc.perform(post("/api/pictures/cat").param("count", "50")).andExpect(status().isBadRequest());
    }

    @Test
    void upstreamFailureReturns502() throws Exception {
        when(fetcher.fetch(any(AnimalType.class))).thenThrow(new PictureFetchException("API down"));
        mvc.perform(post("/api/pictures/cat")).andExpect(status().isBadGateway());
    }
}
