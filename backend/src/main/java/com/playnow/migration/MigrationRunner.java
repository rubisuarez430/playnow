package com.playnow.migration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.CRC32;

/**
 * Versioned database migrations (Flyway style).
 * <p>
 * The files {@code db/migration/V{n}__{description}.sql} are applied in order, each one in its own
 * transaction, and recorded in the table {@code schema_history} with a checksum. A migration that
 * was already applied is never run again, and an applied file that was modified stops the startup.
 * <p>
 * It runs right after the DataSource is created, before JPA starts. When DB_MIGRATION_USER is set,
 * the migrations use those owner credentials and the application can run with a role that has
 * no permission to change the schema.
 */
public class MigrationRunner implements BeanPostProcessor, EnvironmentAware {

    private static final Logger log = LoggerFactory.getLogger(MigrationRunner.class);
    private static final Pattern FILE_NAME = Pattern.compile("V(\\d+)__(.+)\\.sql");
    /** Versions created by the original script database/playnow.sql (schema and sample data). */
    private static final List<Integer> BASELINE_VERSIONS = List.of(1, 3);

    private Environment environment;
    private boolean done;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (bean instanceof DataSource dataSource && !done
                && environment.getProperty("playnow.migration.enabled", Boolean.class, true)) {
            done = true;
            migrate(dataSource);
        }
        return bean;
    }

    /** Applies every pending migration. */
    public void migrate(DataSource dataSource) {
        List<Migration> migrations = loadMigrations();
        try (Connection connection = openConnection(dataSource)) {
            connection.setAutoCommit(true);
            try (Statement st = connection.createStatement()) {
                st.execute("SET TIME ZONE 'America/Bogota'");
            }
            boolean historyExists = tableExists(connection, "schema_history");
            if (!historyExists) {
                createHistoryTable(connection);
            }
            if (!historyExists && tableExists(connection, "users")) {
                baseline(connection, migrations);
            }
            Map<Integer, Long> applied = readHistory(connection);
            int count = 0;
            for (Migration migration : migrations) {
                Long checksum = applied.get(migration.version());
                if (checksum != null) {
                    if (checksum != migration.checksum()) {
                        throw new IllegalStateException("La migración V" + migration.version()
                                + " ya aplicada fue modificada. Cree una migración nueva en lugar de editarla.");
                    }
                    continue;
                }
                apply(connection, migration);
                count++;
            }
            log.info("Migraciones: {} aplicadas en este inicio, {} en total.", count, migrations.size());
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron aplicar las migraciones: " + e.getMessage(), e);
        }
    }

    private Connection openConnection(DataSource dataSource) throws SQLException {
        String user = environment.getProperty("playnow.migration.user", "");
        if (user.isBlank()) {
            return dataSource.getConnection();
        }
        String url = environment.getRequiredProperty("spring.datasource.url");
        String password = environment.getProperty("playnow.migration.password", "");
        log.info("Migraciones con el usuario propietario {}.", user);
        return DriverManager.getConnection(url, user, password);
    }

    /** Existing database created with database/playnow.sql: V1 and V3 are recorded without running them. */
    private void baseline(Connection connection, List<Migration> migrations) throws SQLException {
        for (Migration migration : migrations) {
            if (BASELINE_VERSIONS.contains(migration.version())) {
                record(connection, migration, "baseline");
            }
        }
        log.info("Base de datos existente: se registró la línea base {}.", BASELINE_VERSIONS);
    }

    private void apply(Connection connection, Migration migration) throws SQLException {
        log.info("Aplicando migración V{} - {}", migration.version(), migration.description());
        connection.setAutoCommit(false);
        try (Statement st = connection.createStatement()) {
            st.execute(migration.sql());
            record(connection, migration, "applied");
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private void createHistoryTable(Connection connection) throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("""
                    CREATE TABLE schema_history (
                        version      INTEGER      PRIMARY KEY,
                        description  VARCHAR(200) NOT NULL,
                        checksum     BIGINT       NOT NULL,
                        type         VARCHAR(20)  NOT NULL,
                        installed_at TIMESTAMP    NOT NULL DEFAULT (now() AT TIME ZONE 'America/Bogota')
                    )""");
        }
    }

    private void record(Connection connection, Migration migration, String type) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO schema_history (version, description, checksum, type) VALUES (?, ?, ?, ?)")) {
            ps.setInt(1, migration.version());
            ps.setString(2, migration.description());
            ps.setLong(3, migration.checksum());
            ps.setString(4, type);
            ps.executeUpdate();
        }
    }

    private Map<Integer, Long> readHistory(Connection connection) throws SQLException {
        Map<Integer, Long> applied = new HashMap<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT version, checksum FROM schema_history")) {
            while (rs.next()) {
                applied.put(rs.getInt(1), rs.getLong(2));
            }
        }
        return applied;
    }

    private boolean tableExists(Connection connection, String table) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("SELECT to_regclass(?) IS NOT NULL")) {
            ps.setString(1, "public." + table);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBoolean(1);
            }
        }
    }

    /** Reads the migration files from the classpath, ordered by version. */
    static List<Migration> loadMigrations() {
        try {
            Resource[] resources = new PathMatchingResourcePatternResolver()
                    .getResources("classpath*:db/migration/V*__*.sql");
            List<Migration> migrations = new ArrayList<>();
            for (Resource resource : resources) {
                Matcher m = FILE_NAME.matcher(resource.getFilename());
                if (!m.matches()) {
                    continue;
                }
                String sql = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                migrations.add(new Migration(Integer.parseInt(m.group(1)), m.group(2).replace('_', ' '), sql));
            }
            migrations.sort(Comparator.comparingInt(Migration::version));
            return migrations;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudieron leer las migraciones.", e);
        }
    }

    /** One migration file. */
    record Migration(int version, String description, String sql) {
        /** CRC32 of the content with Unix line endings, so Windows checkouts give the same value. */
        long checksum() {
            return checksumOf(sql);
        }
    }

    static long checksumOf(String sql) {
        CRC32 crc = new CRC32();
        crc.update(sql.replace("\r\n", "\n").getBytes(StandardCharsets.UTF_8));
        return crc.getValue();
    }
}
