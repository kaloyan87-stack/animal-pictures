package com.kaloyan.animalpictures.repository;

import com.kaloyan.animalpictures.model.AnimalPicture;
import com.kaloyan.animalpictures.model.AnimalType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Spring Data generates the SQL from the method name. No implementation needed. */
public interface AnimalPictureRepository extends JpaRepository<AnimalPicture, Long> {

    /** Latest picture for an animal. The id breaks ties if two share the same timestamp. */
    Optional<AnimalPicture> findFirstByAnimalOrderByCreatedAtDescIdDesc(AnimalType animal);
}
