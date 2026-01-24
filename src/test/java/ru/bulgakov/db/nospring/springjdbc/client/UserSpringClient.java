package ru.bulgakov.db.nospring.springjdbc.client;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import ru.bulgakov.db.nospring.springjdbc.mapper.UserRowMapper;
import ru.bulgakov.db.nospring.springjdbc.model.User;
import ru.bulgakov.db.nospring.springjdbc.util.DataSourceConfig;

import java.sql.PreparedStatement;
import java.util.List;

/**
 * Клиент для работы с таблицей users через Spring JDBC
 *
 * СРАВНЕНИЕ: Чистый JDBC vs Spring JDBC
 *
 * ============ Чистый JDBC (было) ============
 *
 * public List<Map<String, Object>> getAllUsers() throws SQLException {
 *     String sql = "SELECT * FROM users";
 *     List<Map<String, Object>> users = new ArrayList<>();
 *
 *     try (Connection conn = DbConnectionManager.getConnection();
 *          PreparedStatement stmt = conn.prepareStatement(sql);
 *          ResultSet rs = stmt.executeQuery()) {
 *
 *         while (rs.next()) {
 *             Map<String, Object> user = new HashMap<>();
 *             user.put("id", rs.getInt("id"));
 *             user.put("email", rs.getString("email"));
 *             // ... много boilerplate кода
 *             users.add(user);
 *         }
 *     }
 *     return users;
 * }
 *
 * ============ Spring JDBC (стало) ============
 *
 * public List<User> getAllUsers() {
 *     return jdbcTemplate.query("SELECT * FROM users", new UserRowMapper());
 * }
 *
 * Преимущества Spring JDBC:
 * - Меньше кода (в 5-10 раз!)
 * - Автоматическое управление ресурсами
 * - Типобезопасность (User вместо Map)
 * - Нет checked SQLException (обертывается в DataAccessException)
 */
public class UserSpringClient {

    private final JdbcTemplate jdbcTemplate;
    private final UserRowMapper userRowMapper;

    public UserSpringClient() {
        this.jdbcTemplate = DataSourceConfig.getJdbcTemplate();
        this.userRowMapper = new UserRowMapper();
    }

    /**
     * Получение всех пользователей
     *
     * jdbcTemplate.query():
     * - Первый аргумент: SQL запрос
     * - Второй аргумент: RowMapper для преобразования результата
     * - Возвращает List<T>
     */
    public List<User> getAllUsers() {
        String sql = "SELECT id, email, first_name, last_name, created_at FROM users ORDER BY id";

        // Одна строка вместо 15+ строк чистого JDBC!
        return jdbcTemplate.query(sql, userRowMapper);
    }

    /**
     * Получение пользователя по ID
     *
     * queryForObject():
     * - Ожидает ровно одну строку результата
     * - Бросает EmptyResultDataAccessException если не найдено
     * - Бросает IncorrectResultSizeDataAccessException если > 1 строки
     */
    public User getUserById(int id) {
        String sql = "SELECT id, email, first_name, last_name, created_at FROM users WHERE id = ?";

        try {
            // ? заменяется на id автоматически (защита от SQL-инъекций)
            return jdbcTemplate.queryForObject(sql, userRowMapper, id);
        } catch (EmptyResultDataAccessException e) {
            // Пользователь не найден - возвращаем null
            return null;
        }
    }

    /**
     * Получение пользователя по email
     */
    public User getUserByEmail(String email) {
        String sql = "SELECT id, email, first_name, last_name, created_at FROM users WHERE email = ?";

        try {
            return jdbcTemplate.queryForObject(sql, userRowMapper, email);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    /**
     * Создание нового пользователя
     *
     * KeyHolder - для получения сгенерированного ID
     *
     * Это более сложный случай, так как нужно:
     * 1. Выполнить INSERT
     * 2. Получить сгенерированный ID
     *
     * Для простых INSERT без возврата ID можно использовать:
     * jdbcTemplate.update("INSERT INTO users (email) VALUES (?)", email);
     */
    public int createUser(String email, String firstName, String lastName) {
        String sql = "INSERT INTO users (email, first_name, last_name) VALUES (?, ?, ?)";

        // KeyHolder хранит сгенерированные БД ключи
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            // PreparedStatementCreator - функциональный интерфейс
            // ВАЖНО: указываем конкретную колонку "id" вместо RETURN_GENERATED_KEYS
            // PostgreSQL иначе возвращает ВСЮ строку, что вызывает ошибку в getKey()
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, email);
            ps.setString(2, firstName);
            ps.setString(3, lastName);
            return ps;
        }, keyHolder);

        // Извлекаем сгенерированный ID
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Failed to retrieve generated key");
        }
        return key.intValue();
    }

    /**
     * Удаление пользователя
     *
     * jdbcTemplate.update():
     * - Используется для INSERT, UPDATE, DELETE
     * - Возвращает количество затронутых строк
     */
    public boolean deleteUser(int id) {
        String sql = "DELETE FROM users WHERE id = ?";

        int deletedRows = jdbcTemplate.update(sql, id);
        return deletedRows > 0;
    }

    /**
     * Подсчет пользователей
     *
     * queryForObject() с типом результата:
     * - Третий аргумент - класс ожидаемого результата
     * - Автоматическое преобразование скалярного значения
     */
    public int countUsers() {
        String sql = "SELECT COUNT(*) FROM users";

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }
}
