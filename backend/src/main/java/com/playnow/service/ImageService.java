package com.playnow.service;

import com.playnow.exception.BusinessRuleException;
import com.playnow.exception.ResourceNotFoundException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Stores the product images in the table product_images (maximum 2 MB, JPG, PNG or WEBP).
 * The real type is detected from the first bytes of the file, not from its name, so a
 * file renamed to .jpg is rejected.
 */
@Service
public class ImageService {

    public static final int MAX_BYTES = 2 * 1024 * 1024;

    /** Image stored for a product. */
    public record StoredImage(String contentType, byte[] data) {
    }

    private final JdbcTemplate jdbcTemplate;

    public ImageService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void save(Integer productId, byte[] data) {
        String type = detectType(data);
        jdbcTemplate.update("""
                INSERT INTO product_images (product_id, content_type, data, size_bytes)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (product_id) DO UPDATE
                   SET content_type = EXCLUDED.content_type, data = EXCLUDED.data,
                       size_bytes = EXCLUDED.size_bytes,
                       updated_at = now() AT TIME ZONE 'America/Bogota'""",
                productId, type, data, data.length);
    }

    @Transactional(readOnly = true)
    public StoredImage load(Integer productId) {
        List<StoredImage> rows = jdbcTemplate.query(
                "SELECT content_type, data FROM product_images WHERE product_id = ?",
                (rs, i) -> new StoredImage(rs.getString(1), rs.getBytes(2)), productId);
        if (rows.isEmpty()) {
            throw new ResourceNotFoundException("El producto no tiene imagen.");
        }
        return rows.get(0);
    }

    /** Detects JPG, PNG or WEBP from the file signature ("magic numbers"). */
    static String detectType(byte[] data) {
        if (data == null || data.length == 0) {
            throw new BusinessRuleException("image", "Seleccione una imagen.");
        }
        if (data.length > MAX_BYTES) {
            throw new BusinessRuleException("image", "La imagen no puede superar 2 MB.");
        }
        if (data.length > 3 && (data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8 && (data[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if (data.length > 8 && (data[0] & 0xFF) == 0x89 && data[1] == 'P' && data[2] == 'N' && data[3] == 'G') {
            return "image/png";
        }
        if (data.length > 12 && data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F'
                && data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P') {
            return "image/webp";
        }
        throw new BusinessRuleException("image", "La imagen debe ser JPG, PNG o WEBP.");
    }
}
