package ru.bulgakov.db.nospring.springjdbc.mapper;

import org.springframework.jdbc.core.RowMapper;
import ru.bulgakov.db.nospring.springjdbc.model.Booking;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * RowMapper для преобразования строки ResultSet в объект Booking
 *
 * Этот маппер используется для простых SELECT без JOIN.
 * Для JOIN с users используйте BookingWithUserRowMapper.
 */
public class BookingRowMapper implements RowMapper<Booking> {

    @Override
    public Booking mapRow(ResultSet rs, int rowNum) throws SQLException {
        return Booking.builder()
                .id(rs.getInt("id"))
                .userId(rs.getInt("user_id"))
                .hotelName(rs.getString("hotel_name"))
                .checkIn(dateToLocalDate(rs.getDate("check_in")))
                .checkOut(dateToLocalDate(rs.getDate("check_out")))
                .totalPrice(rs.getBigDecimal("total_price"))
                .status(rs.getString("status"))
                .build();
    }

    /**
     * Безопасное преобразование java.sql.Date в LocalDate
     */
    private java.time.LocalDate dateToLocalDate(Date date) {
        return date != null ? date.toLocalDate() : null;
    }
}
