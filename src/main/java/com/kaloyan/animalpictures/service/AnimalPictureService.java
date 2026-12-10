package com.kaloyan.animalpictures.service;

import com.kaloyan.animalpictures.model.AnimalPicture;
import com.kaloyan.animalpictures.model.AnimalType;
import com.kaloyan.animalpictures.repository.AnimalPictureRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Business logic: fetch N pictures, store them, return the latest one. */
@Service
public class AnimalPictureService {

    private final PictureFetcher fetcher;
    private final AnimalPictureRepository repository;

    public AnimalPictureService(PictureFetcher fetcher, AnimalPictureRepository repository) {
        this.fetcher = fetcher;
        this.repository = repository;
    }

    public List<AnimalPicture> fetchAndSave(AnimalType animal, int count) {
        List<AnimalPicture> saved = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            PictureFetcher.FetchedPicture picture;
            try {
                picture = fetcher.fetch(animal);
            } catch (RestClientException e) {
                throw new PictureFetchException(
                        "Could not fetch a " + animal.name().toLowerCase() + " picture: " + e.getMessage(), e);
            }
            saved.add(repository.save(
                    new AnimalPicture(animal, picture.data(), picture.contentType(), picture.sourceUrl())));
        }
        return saved;
    }

    public Optional<AnimalPicture> findLatest(AnimalType animal) {
        return repository.findFirstByAnimalOrderByCreatedAtDescIdDesc(animal);
    }

    public Optional<AnimalPicture> findById(Long id) {
        return repository.findById(id);
    }
}
