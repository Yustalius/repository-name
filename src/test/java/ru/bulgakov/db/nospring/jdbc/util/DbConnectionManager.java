package ru.bulgakov.db.nospring.jdbc.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Утилитный класс для управления подключениями к БД
 *
 * Паттерн: Utility Class (статические методы, приватный конструктор)
 *
 * В реальных проектах вместо этого используют:
 * - Connection Pool (HikariCP, Apache DBCP)
 * - Spring DataSource
 * - Hibernate SessionFactory
 *
 * Но для понимания основ JDBC важно знать как работает "голое" подключение.
 */
public final class DbConnectionManager {

    // Параметры подключения к БД
    // В реальных проектах хранятся в конфигурационных файлах или переменных окружения
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/booking_db";
    private static final String DB_USER = "test_user";
    private static final String DB_PASSWORD = "test_pass";

    // Приватный конструктор - нельзя создать экземпляр утилитного класса
    private DbConnectionManager() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Получение нового соединения с БД
     *
     * ВАЖНО о Connection:
     * - Каждый вызов создает НОВОЕ соединение (это дорогая операция!)
     * - Connection ОБЯЗАТЕЛЬНО нужно закрывать после использования
     * - При незакрытых соединениях происходит "connection leak"
     * - В production используют Connection Pool для переиспользования соединений
     *
     * @return новое соединение с БД
     * @throws SQLException если не удалось подключиться
     */
    public static Connection getConnection() throws SQLException {
        /*
         * DriverManager.getConnection():
         * 1. Ищет подходящий JDBC драйвер по URL (jdbc:postgresql://...)
         * 2. Загружает драйвер (PostgreSQL driver регистрируется автоматически)
         * 3. Устанавливает TCP соединение с сервером БД
         * 4. Выполняет аутентификацию
         * 5. Возвращает объект Connection
         */
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Получение соединения с кастомными параметрами
     * Полезно для тестирования с разными БД
     */
    public static Connection getConnection(String url, String user, String password) throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Проверка доступности БД
     *
     * @return true если БД доступна
     */
    public static boolean isDatabaseAvailable() {
        try (Connection conn = getConnection()) {
            return conn.isValid(5); // таймаут 5 секунд
        } catch (SQLException e) {
            return false;
        }
    }
}
