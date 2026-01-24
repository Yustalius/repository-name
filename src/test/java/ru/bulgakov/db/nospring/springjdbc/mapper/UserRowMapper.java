package ru.bulgakov.db.nospring.springjdbc.mapper;

import org.springframework.jdbc.core.RowMapper;
import ru.bulgakov.db.nospring.springjdbc.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * RowMapper для преобразования строки ResultSet в объект User
 *
 * RowMapper - это интерфейс Spring JDBC для маппинга строк ResultSet.
 *
 * СРАВНЕНИЕ ПОДХОДОВ:
 *
 * 1. Чистый JDBC (как было раньше):
 *    while (rs.next()) {
 *        Map<String, Object> user = new HashMap<>();
 *        user.put("id", rs.getInt("id"));
 *        user.put("email", rs.getString("email"));
 *        // ... много повторяющегося кода
 *    }
 *
 * 2. Spring JDBC с RowMapper:
 *    List<User> users = jdbcTemplate.query(sql, new UserRowMapper());
 *    // Маппинг инкапсулирован в отдельном классе
 *
 * Преимущества RowMapper:
 * - Переиспользуемость (один маппер для всех запросов к users)
 * - Типобезопасность (возвращает User, а не Map)
 * - Тестируемость (можно замокать)
 * - Читаемость кода
 */
public class UserRowMapper implements RowMapper<User> {

    /**
     * Преобразование одной строки ResultSet в объект User
     *
     * @param rs ResultSet, позиционированный на текущей строке
     * @param rowNum номер строки (для логирования/отладки)
     * @return объект User с данными из текущей строки
     */
    @Override
    public User mapRow(ResultSet rs, int rowNum) throws SQLException {
        /*
         * Используем Builder паттерн (Lombok @Builder):
         * - Читаемый код
         * - Не нужно помнить порядок параметров конструктора
         * - Можно пропускать необязательные поля
         */
        return User.builder()
                .id(rs.getInt("id"))
                .email(rs.getString("email"))
                .firstName(rs.getString("first_name"))
                .lastName(rs.getString("last_name"))
                .createdAt(timestampToLocalDateTime(rs.getTimestamp("created_at")))
                .build();
    }

    /**
     * Безопасное преобразование Timestamp в LocalDateTime
     * Timestamp может быть null, поэтому нужна проверка
     */
    private java.time.LocalDateTime timestampToLocalDateTime(Timestamp timestamp) {
        return timestamp != null ? timestamp.toLocalDateTime() : null;
    }
}
