package com.kaloyan.animalpictures.model;

import jakarta.persistence.*;

import java.time.Instant;

/** One stored picture. The image bytes are saved in the database itself (not just the URL),
 *  because the source APIs return random images and the URL alone would not show the same picture again. */
@Entity
@Table(name = "animal_picture")
public class AnimalPicture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnimalType animal;

    @Lob
    @Column(nullable = false)
    private byte[] imageData;

    @Column(nullable = false)
    private String contentType;

    private String sourceUrl;

    @Column(nullable = false)
    private Instant createdAt;

    protected AnimalPicture() {
        // required by JPA
    }

    public AnimalPicture(AnimalType animal, byte[] imageData, String contentType, String sourceUrl) {
        this.animal = animal;
        this.imageData = imageData;
        this.contentType = contentType;
        this.sourceUrl = sourceUrl;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public AnimalType getAnimal() { return animal; }
    public byte[] getImageData() { return imageData; }
    public String getContentType() { return contentType; }
    public String getSourceUrl() { return sourceUrl; }
    public Instant getCreatedAt() { return createdAt; }
}
