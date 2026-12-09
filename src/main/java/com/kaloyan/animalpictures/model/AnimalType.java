package com.kaloyan.animalpictures.model;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Supported animals and the public API each one is fetched from.
 *
 * placekitten.com is down (HTTP 521), so cats come from cataas.com ("Cat as a service"),
 * listed under Animals at https://github.com/public-apis/public-apis.
 *
 * place.dog and placebear.com return the same image for the same size, so a random
 * size is picked on every call to get a different picture.
 */
public enum AnimalType {

    CAT {
        @Override
        public String randomPictureUrl() {
            // Cache-buster so every request returns a new random cat
            return "https://cataas.com/cat?width=" + randomSize() + "&t=" + System.nanoTime();
        }
    },
    DOG {
        @Override
        public String randomPictureUrl() {
            return "https://place.dog/" + randomSize() + "/" + randomSize();
        }
    },
    BEAR {
        @Override
        public String randomPictureUrl() {
            return "https://placebear.com/" + randomSize() + "/" + randomSize();
        }
    };

    public abstract String randomPictureUrl();

    private static int randomSize() {
        return ThreadLocalRandom.current().nextInt(200, 501);
    }

    /** Accepts "cat", "Cat", "CAT" etc. Throws IllegalArgumentException for unknown animals. */
    public static AnimalType fromString(String value) {
        try {
            return AnimalType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unknown animal '" + value + "'. Supported: cat, dog, bear");
        }
    }
}
