package ru.bulgakov.db.nospring.springjdbc.client;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import ru.bulgakov.db.nospring.springjdbc.mapper.BookingRowMapper;
import ru.bulgakov.db.nospring.springjdbc.mapper.BookingWithUserRowMapper;
import ru.bulgakov.db.nospring.springjdbc.model.Booking;
import ru.bulgakov.db.nospring.springjdbc.util.DataSourceConfig;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;

/**
 * Клиент для работы с таблицей bookings через Spring JDBC
 *
 * Демонстрирует:
 * - Разные RowMapper для разных запросов
 * - JOIN запросы
 * - Работу с датами и BigDecimal
 */
public class BookingSpringClient {

    private final JdbcTemplate jdbcTemplate;
    private final BookingRowMapper bookingRowMapper;
    private final BookingWithUserRowMapper bookingWithUserRowMapper;

    public BookingSpringClient() {
        this.jdbcTemplate = DataSourceConfig.getJdbcTemplate();
        this.bookingRowMapper = new BookingRowMapper();
        this.bookingWithUserRowMapper = new BookingWithUserRowMapper();
    }

    /**
     * Получение бронирований пользователя с JOIN
     *
     * Используем BookingWithUserRowMapper, так как результат
     * содержит поля из обеих таблиц (bookings и users)
     */
    public List<Booking> getUserBookings(int userId) {
        String sql = """
                SELECT
                    b.id AS booking_id,
                    b.user_id,
                    b.hotel_name,
                    b.check_in,
                    b.check_out,
                    b.total_price,
                    b.status,
                    u.email AS user_email,
                    u.first_name,
                    u.last_name
                FROM bookings b
                INNER JOIN users u ON b.user_id = u.id
                WHERE u.id = ?
                ORDER BY b.check_in DESC
                """;

        // userId передается как параметр - защита от SQL-инъекций
        return jdbcTemplate.query(sql, bookingWithUserRowMapper, userId);
    }

    /**
     * Получение бронирования по ID
     */
    public Booking getBookingById(int bookingId) {
        String sql = "SELECT id, user_id, hotel_name, check_in, check_out, total_price, status " +
                     "FROM bookings WHERE id = ?";

        try {
            return jdbcTemplate.queryForObject(sql, bookingRowMapper, bookingId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    /**
     * Создание бронирования
     *
     * Демонстрирует работу с разными типами данных:
     * - LocalDate -> java.sql.Date
     * - BigDecimal (для денег)
     */
    public int createBooking(int userId, String hotelName, LocalDate checkIn,
                             LocalDate checkOut, BigDecimal totalPrice, String status) {
        String sql = """
                INSERT INTO bookings (user_id, hotel_name, check_in, check_out, total_price, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            // Указываем только колонку "id" для возврата (PostgreSQL особенность)
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setInt(1, userId);
            ps.setString(2, hotelName);
            ps.setDate(3, Date.valueOf(checkIn));
            ps.setDate(4, Date.valueOf(checkOut));
            ps.setBigDecimal(5, totalPrice);
            ps.setString(6, status);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Failed to retrieve generated key");
        }
        return key.intValue();
    }

    /**
     * Обновление статуса бронирования
     *
     * Простой UPDATE с двумя параметрами
     */
    public boolean updateBookingStatus(int bookingId, String newStatus) {
        String sql = "UPDATE bookings SET status = ? WHERE id = ?";

        // Параметры передаются в порядке плейсхолдеров
        int updatedRows = jdbcTemplate.update(sql, newStatus, bookingId);
        return updatedRows > 0;
    }

    /**
     * Удаление бронирования
     */
    public boolean deleteBooking(int bookingId) {
        String sql = "DELETE FROM bookings WHERE id = ?";

        int deletedRows = jdbcTemplate.update(sql, bookingId);
        return deletedRows > 0;
    }

    /**
     * Получение бронирований по статусу
     *
     * query() с параметрами:
     * - SQL запрос
     * - RowMapper
     * - Параметры (varargs)
     */
    public List<Booking> getBookingsByStatus(String status) {
        String sql = "SELECT id, user_id, hotel_name, check_in, check_out, total_price, status " +
                     "FROM bookings WHERE status = ? ORDER BY check_in";

        return jdbcTemplate.query(sql, bookingRowMapper, status);
    }

    /**
     * Подсчет бронирований пользователя
     */
    public int countUserBookings(int userId) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE user_id = ?";

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
        return count != null ? count : 0;
    }
}
