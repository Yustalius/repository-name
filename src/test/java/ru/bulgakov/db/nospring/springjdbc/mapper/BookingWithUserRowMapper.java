package ru.bulgakov.db.nospring.springjdbc.mapper;

import org.springframework.jdbc.core.RowMapper;
import ru.bulgakov.db.nospring.springjdbc.model.Booking;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * RowMapper для результата JOIN bookings + users
 *
 * Этот маппер используется когда SELECT возвращает данные
 * из обеих таблиц (bookings и users).
 *
 * SQL пример:
 * SELECT b.*, u.email AS user_email, u.first_name, u.last_name
 * FROM bookings b
 * JOIN users u ON b.user_id = u.id
 */
public class BookingWithUserRowMapper implements RowMapper<Booking> {

    @Override
    public Booking mapRow(ResultSet rs, int rowNum) throws SQLException {
        return Booking.builder()
                // Поля из таблицы bookings
                .id(rs.getInt("booking_id"))
                .userId(rs.getInt("user_id"))
                .hotelName(rs.getString("hotel_name"))
                .checkIn(dateToLocalDate(rs.getDate("check_in")))
                .checkOut(dateToLocalDate(rs.getDate("check_out")))
                .totalPrice(rs.getBigDecimal("total_price"))
                .status(rs.getString("status"))
                // Поля из таблицы users (JOIN)
                .userEmail(rs.getString("user_email"))
                .userFirstName(rs.getString("first_name"))
                .userLastName(rs.getString("last_name"))
                .build();
    }

    private java.time.LocalDate dateToLocalDate(Date date) {
        return date != null ? date.toLocalDate() : null;
    }
}
