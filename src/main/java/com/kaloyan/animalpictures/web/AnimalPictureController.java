package com.kaloyan.animalpictures.web;

import com.kaloyan.animalpictures.model.AnimalPicture;
import com.kaloyan.animalpictures.model.AnimalType;
import com.kaloyan.animalpictures.service.AnimalPictureService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

/**
 * REST API
 *   POST /api/pictures/{animal}?count=3   fetch 3 random pictures and store them (count 1-10, default 1)
 *   GET  /api/pictures/{animal}/latest    return the last stored picture as an image
 *   GET  /api/images/{id}                 return one stored picture by its id (used by the UI thumbnails)
 */
@RestController
@RequestMapping("/api")
@Validated
public class AnimalPictureController {

    private final AnimalPictureService service;

    public AnimalPictureController(AnimalPictureService service) {
        this.service = service;
    }

    @PostMapping("/pictures/{animal}")
    public ResponseEntity<List<PictureInfo>> fetchAndSave(
            @PathVariable String animal,
            @RequestParam(defaultValue = "1") @Min(1) @Max(10) int count) {

        List<PictureInfo> saved = service.fetchAndSave(AnimalType.fromString(animal), count)
                .stream()
                .map(PictureInfo::from)
                .toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/pictures/{animal}/latest")
    public ResponseEntity<byte[]> latest(@PathVariable String animal) {
        AnimalType type = AnimalType.fromString(animal);
        return service.findLatest(type)
                .map(AnimalPictureController::asImage)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/images/{id}")
    public ResponseEntity<byte[]> byId(@PathVariable Long id) {
        return service.findById(id)
                .map(AnimalPictureController::asImage)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** Sends the stored bytes back with the right content type, so the browser shows them as a picture. */
    private static ResponseEntity<byte[]> asImage(AnimalPicture p) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(p.getContentType()))
                .header("X-Picture-Id", String.valueOf(p.getId()))
                .body(p.getImageData());
    }

    /** What the POST returns: metadata only, not the image bytes. */
    public record PictureInfo(Long id, String animal, String contentType, int sizeBytes,
                              String sourceUrl, Instant createdAt) {
        static PictureInfo from(AnimalPicture p) {
            return new PictureInfo(p.getId(), p.getAnimal().name().toLowerCase(), p.getContentType(),
                    p.getImageData().length, p.getSourceUrl(), p.getCreatedAt());
        }
    }
}
