package ru.bulgakov.db.nospring.springjdbc.util;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

/**
 * Конфигурация DataSource и JdbcTemplate для Spring JDBC
 *
 * SPRING JDBC vs ЧИСТЫЙ JDBC:
 *
 * Чистый JDBC (что мы делали раньше):
 * - Ручное управление Connection, Statement, ResultSet
 * - Ручное закрытие ресурсов (try-with-resources)
 * - Много boilerplate кода
 * - Ручная обработка SQLException
 *
 * Spring JDBC:
 * - JdbcTemplate берет на себя управление ресурсами
 * - Автоматическое закрытие Connection, Statement, ResultSet
 * - Преобразование SQLException в понятные RuntimeException
 * - Меньше кода, меньше ошибок
 *
 * В реальных Spring Boot приложениях:
 * - DataSource настраивается в application.properties
 * - JdbcTemplate создается автоматически (автоконфигурация)
 * - Часто используют HikariCP как connection pool
 */
public final class DataSourceConfig {

    private static final String DB_URL = "jdbc:postgresql://localhost:5432/booking_db";
    private static final String DB_USER = "test_user";
    private static final String DB_PASSWORD = "test_pass";
    private static final String DB_DRIVER = "org.postgresql.Driver";

    // Singleton для DataSource и JdbcTemplate
    private static DataSource dataSource;
    private static JdbcTemplate jdbcTemplate;

    private DataSourceConfig() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Получение DataSource
     *
     * DataSource - это фабрика для создания Connection.
     * Преимущества перед DriverManager.getConnection():
     * - Может использовать connection pooling
     * - Поддерживает JNDI lookup
     * - Легко заменить реализацию (HikariCP, Apache DBCP, etc.)
     *
     * DriverManagerDataSource - простая реализация для тестов.
     * В production используйте HikariDataSource!
     */
    public static synchronized DataSource getDataSource() {
        if (dataSource == null) {
            DriverManagerDataSource ds = new DriverManagerDataSource();
            ds.setDriverClassName(DB_DRIVER);
            ds.setUrl(DB_URL);
            ds.setUsername(DB_USER);
            ds.setPassword(DB_PASSWORD);
            dataSource = ds;
        }
        return dataSource;
    }

    /**
     * Получение JdbcTemplate
     *
     * JdbcTemplate - главный класс Spring JDBC:
     * - Выполняет SQL запросы
     * - Управляет ресурсами (Connection, Statement, ResultSet)
     * - Обрабатывает исключения
     * - Поддерживает RowMapper для маппинга результатов
     *
     * Основные методы:
     * - query() / queryForList() - SELECT запросы
     * - queryForObject() - SELECT одной записи
     * - update() - INSERT, UPDATE, DELETE
     * - execute() - DDL запросы
     */
    public static synchronized JdbcTemplate getJdbcTemplate() {
        if (jdbcTemplate == null) {
            jdbcTemplate = new JdbcTemplate(getDataSource());
        }
        return jdbcTemplate;
    }

    /**
     * Проверка доступности БД
     */
    public static boolean isDatabaseAvailable() {
        try {
            getJdbcTemplate().queryForObject("SELECT 1", Integer.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
