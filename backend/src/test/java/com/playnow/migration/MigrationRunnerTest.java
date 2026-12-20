package com.playnow.migration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the migration files and checksums.
 */
class MigrationRunnerTest {

    @Test
    @DisplayName("Migration files are found and ordered by version")
    void loadsInOrder() {
        List<MigrationRunner.Migration> migrations = MigrationRunner.loadMigrations();

        assertTrue(migrations.size() >= 3);
        for (int i = 0; i < migrations.size(); i++) {
            assertEquals(i + 1, migrations.get(i).version());
        }
        assertTrue(migrations.get(0).sql().contains("CREATE TABLE users"));
    }

    @Test
    @DisplayName("The checksum is the same with Windows and Unix line endings")
    void checksumIgnoresLineEndings() {
        assertEquals(MigrationRunner.checksumOf("SELECT 1;\nSELECT 2;\n"),
                MigrationRunner.checksumOf("SELECT 1;\r\nSELECT 2;\r\n"));
    }

    @Test
    @DisplayName("Any change in the content changes the checksum")
    void checksumDetectsChanges() {
        assertNotEquals(MigrationRunner.checksumOf("SELECT 1;"), MigrationRunner.checksumOf("SELECT 2;"));
    }
}
