package ru.bulgakov.db.nospring.jdbc.client;

import ru.bulgakov.db.nospring.jdbc.util.DbConnectionManager;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Клиент для работы с таблицей bookings
 *
 * Демонстрирует:
 * - JOIN запросы
 * - Работу с разными типами данных (Date, Decimal)
 * - UPDATE и DELETE операции
 */
public class BookingDbClient {

    /**
     * Получение всех бронирований пользователя с данными пользователя (JOIN)
     *
     * Демонстрирует:
     * - INNER JOIN двух таблиц
     * - Алиасы колонок (AS)
     * - Text blocks (Java 15+) для многострочных SQL
     */
    public List<Map<String, Object>> getUserBookings(int userId) throws SQLException {
        /*
         * Text blocks (""" """) - Java 15+:
         * - Многострочные строки без конкатенации
         * - Сохраняют форматирование
         * - Удобны для SQL запросов
         */
        String sql = """
                SELECT
                    b.id AS booking_id,
                    b.hotel_name,
                    b.check_in,
                    b.check_out,
                    b.total_price,
                    b.status,
                    u.id AS user_id,
                    u.email AS user_email,
                    u.first_name,
                    u.last_name
                FROM bookings b
                INNER JOIN users u ON b.user_id = u.id
                WHERE u.id = ?
                ORDER BY b.check_in DESC
                """;

        List<Map<String, Object>> bookings = new ArrayList<>();

        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapRowToBooking(rs));
                }
            }
        }

        return bookings;
    }

    /**
     * Получение бронирования по ID
     */
    public Map<String, Object> getBookingById(int bookingId) throws SQLException {
        String sql = """
                SELECT id, user_id, hotel_name, check_in, check_out, total_price, status
                FROM bookings
                WHERE id = ?
                """;

        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookingId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> booking = new HashMap<>();
                    booking.put("id", rs.getInt("id"));
                    booking.put("user_id", rs.getInt("user_id"));
                    booking.put("hotel_name", rs.getString("hotel_name"));
                    booking.put("check_in", rs.getDate("check_in"));
                    booking.put("check_out", rs.getDate("check_out"));
                    booking.put("total_price", rs.getBigDecimal("total_price"));
                    booking.put("status", rs.getString("status"));
                    return booking;
                }
                return null;
            }
        }
    }

    /**
     * Создание бронирования
     *
     * @return ID созданного бронирования
     */
    public int createBooking(int userId, String hotelName, LocalDate checkIn,
                             LocalDate checkOut, BigDecimal totalPrice, String status) throws SQLException {
        String sql = """
                INSERT INTO bookings (user_id, hotel_name, check_in, check_out, total_price, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, userId);
            stmt.setString(2, hotelName);
            // LocalDate -> java.sql.Date для JDBC
            stmt.setDate(3, Date.valueOf(checkIn));
            stmt.setDate(4, Date.valueOf(checkOut));
            stmt.setBigDecimal(5, totalPrice);
            stmt.setString(6, status);

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                throw new SQLException("Creating booking failed, no ID obtained");
            }
        }
    }

    /**
     * Обновление статуса бронирования
     *
     * Демонстрирует:
     * - UPDATE запрос
     * - Проверка количества обновленных строк
     *
     * @return true если обновление успешно
     */
    public boolean updateBookingStatus(int bookingId, String newStatus) throws SQLException {
        String sql = "UPDATE bookings SET status = ? WHERE id = ?";

        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus);
            stmt.setInt(2, bookingId);

            /*
             * executeUpdate() возвращает количество затронутых строк:
             * - 0 = запись не найдена или не изменилась
             * - 1+ = успешно обновлено N записей
             */
            int updatedRows = stmt.executeUpdate();
            return updatedRows > 0;
        }
    }

    /**
     * Удаление бронирования
     *
     * @return true если удаление успешно
     */
    public boolean deleteBooking(int bookingId) throws SQLException {
        String sql = "DELETE FROM bookings WHERE id = ?";

        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookingId);

            int deletedRows = stmt.executeUpdate();
            return deletedRows > 0;
        }
    }

    /**
     * Получение всех бронирований с определенным статусом
     */
    public List<Map<String, Object>> getBookingsByStatus(String status) throws SQLException {
        String sql = """
                SELECT id, user_id, hotel_name, check_in, check_out, total_price, status
                FROM bookings
                WHERE status = ?
                ORDER BY check_in
                """;

        List<Map<String, Object>> bookings = new ArrayList<>();

        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> booking = new HashMap<>();
                    booking.put("id", rs.getInt("id"));
                    booking.put("user_id", rs.getInt("user_id"));
                    booking.put("hotel_name", rs.getString("hotel_name"));
                    booking.put("check_in", rs.getDate("check_in"));
                    booking.put("check_out", rs.getDate("check_out"));
                    booking.put("total_price", rs.getBigDecimal("total_price"));
                    booking.put("status", rs.getString("status"));
                    bookings.add(booking);
                }
            }
        }

        return bookings;
    }

    /**
     * Подсчет бронирований пользователя
     */
    public int countUserBookings(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE user_id = ?";

        try (Connection conn = DbConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        }
    }

    /**
     * Маппинг строки ResultSet в Map (для JOIN результата)
     */
    private Map<String, Object> mapRowToBooking(ResultSet rs) throws SQLException {
        Map<String, Object> booking = new HashMap<>();

        booking.put("booking_id", rs.getInt("booking_id"));
        booking.put("hotel_name", rs.getString("hotel_name"));

        /*
         * Работа с датами в JDBC:
         * - java.sql.Date - только дата (без времени)
         * - java.sql.Timestamp - дата + время
         * - java.sql.Time - только время
         *
         * Для конвертации в современные типы (Java 8+):
         * - rs.getDate().toLocalDate() -> LocalDate
         * - rs.getTimestamp().toLocalDateTime() -> LocalDateTime
         */
        booking.put("check_in", rs.getDate("check_in"));
        booking.put("check_out", rs.getDate("check_out"));

        /*
         * BigDecimal для денежных сумм:
         * - НЕ используйте double/float для денег! (потеря точности)
         * - BigDecimal обеспечивает точные вычисления
         */
        booking.put("total_price", rs.getBigDecimal("total_price"));
        booking.put("status", rs.getString("status"));

        // Данные из JOIN с таблицей users
        booking.put("user_id", rs.getInt("user_id"));
        booking.put("user_email", rs.getString("user_email"));
        booking.put("first_name", rs.getString("first_name"));
        booking.put("last_name", rs.getString("last_name"));

        return booking;
    }
}
