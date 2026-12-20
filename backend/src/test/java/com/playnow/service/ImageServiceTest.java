package com.playnow.service;

import com.playnow.exception.BusinessRuleException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of the image type detection.
 */
class ImageServiceTest {

    @Test
    @DisplayName("JPG, PNG and WEBP are detected from their first bytes")
    void detectsValidTypes() {
        assertEquals("image/jpeg", ImageService.detectType(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x10}));
        assertEquals("image/png", ImageService.detectType(
                new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0}));
        assertEquals("image/webp", ImageService.detectType("RIFF0000WEBPVP8 ".getBytes(StandardCharsets.US_ASCII)));
    }

    @Test
    @DisplayName("A text file renamed to .jpg is rejected")
    void rejectsFakeImage() {
        assertThrows(BusinessRuleException.class,
                () -> ImageService.detectType("not an image".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    @DisplayName("Empty files and files over 2 MB are rejected")
    void rejectsSize() {
        assertThrows(BusinessRuleException.class, () -> ImageService.detectType(new byte[0]));
        byte[] big = new byte[ImageService.MAX_BYTES + 1];
        big[0] = (byte) 0xFF;
        big[1] = (byte) 0xD8;
        big[2] = (byte) 0xFF;
        assertThrows(BusinessRuleException.class, () -> ImageService.detectType(big));
    }
}
