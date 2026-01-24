package ru.bulgakov.db.nospring.jdbc.client;

import ru.bulgakov.db.nospring.jdbc.util.DbConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Клиент для работы с таблицей users
 *
 * Паттерн: DAO (Data Access Object) - изолирует логику работы с БД
 *
 * Преимущества DAO:
 * - Разделение ответственности (бизнес-логика отдельно от работы с БД)
 * - Легко тестировать (можно подменить мок-реализацию)
 * - Легко менять БД (вся логика в одном месте)
 */
public class UserDbClient {

  /**
   * Получение всех пользователей
   *
   * Демонстрирует:
   * - SELECT без параметров
   * - Итерация по ResultSet
   * - try-with-resources для автоматического закрытия ресурсов
   */
  public List<Map<String, Object>> getAllUsers() {
    String sql = "SELECT id, email, first_name, last_name, created_at FROM users ORDER BY id";

    List<Map<String, Object>> users = new ArrayList<>();

    /*
     * try-with-resources (Java 7+):
     * - Автоматически вызывает close() для всех ресурсов в скобках
     * - Закрывает в обратном порядке: ResultSet -> PreparedStatement -> Connection
     * - Работает даже при возникновении исключений
     * - Ресурс должен реализовывать интерфейс AutoCloseable
     */
    Connection conn = null;
    ResultSet rs = null;
    try {
       conn = DbConnectionManager.getConnection();
      PreparedStatement stmt = conn.prepareStatement(sql);
      rs = stmt.executeQuery();
      while (rs.next()) {
        users.add(mapRowToUser(rs));
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    } finally {

    }

    /*
     * ResultSet - курсор для чтения результатов:
     * - Изначально указывает ПЕРЕД первой строкой
     * - next() перемещает на следующую строку и возвращает true/false
     * - get*() методы читают значения колонок текущей строки
     */


    return users;
  }

  /**
   * Получение пользователя по ID
   *
   * ВАЖНО О SQL-ИНЪЕКЦИЯХ:
   *
   * ❌ ОПАСНО - конкатенация строк:
   * String sql = "SELECT * FROM users WHERE id = " + id;
   *
   * Если id = "1 OR 1=1", SQL станет:
   * SELECT * FROM users WHERE id = 1 OR 1=1  -- вернет ВСЕ записи!
   *
   * Еще хуже: id = "1; DROP TABLE users; --"
   * SELECT * FROM users WHERE id = 1; DROP TABLE users; --  -- удалит таблицу!
   *
   * ✅ БЕЗОПАСНО - PreparedStatement с плейсхолдерами (?):
   * Значения экранируются, спецсимволы обрабатываются как данные, не как SQL
   */
  public Map<String, Object> getUserById(int id) throws SQLException {
    // ? - плейсхолдер, будет безопасно заменен на значение
    String sql = "SELECT id, email, first_name, last_name, created_at FROM users WHERE id = ?";

    try (Connection conn = DbConnectionManager.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

      // Индексация параметров начинается с 1 (не с 0!)
      stmt.setInt(1, id);

      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          return mapRowToUser(rs);
        }
        return null; // пользователь не найден
      }
    }
  }

  /**
   * Получение пользователя по email
   */
  public Map<String, Object> getUserByEmail(String email) throws SQLException {
    String sql = "SELECT id, email, first_name, last_name, created_at FROM users WHERE email = ?";

    try (Connection conn = DbConnectionManager.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, email);

      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          return mapRowToUser(rs);
        }
        return null;
      }
    }
  }

  /**
   * Создание нового пользователя
   *
   * Демонстрирует:
   * - INSERT с параметрами
   * - Получение auto-generated ID через RETURN_GENERATED_KEYS
   * - executeUpdate() вместо executeQuery()
   *
   * @return ID созданного пользователя
   */
  public int createUser(String email, String firstName, String lastName) throws SQLException {
    String sql = "INSERT INTO users (email, first_name, last_name) VALUES (?, ?, ?)";

    try (Connection conn = DbConnectionManager.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

      stmt.setString(1, email);
      stmt.setString(2, firstName);
      stmt.setString(3, lastName);

      int affectedRows = stmt.executeUpdate();

      if (affectedRows == 0) {
        throw new SQLException("Creating user failed, no rows affected");
      }

      // Получаем сгенерированный ID
      try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
        if (generatedKeys.next()) {
          return generatedKeys.getInt(1);
        } else {
          throw new SQLException("Creating user failed, no ID obtained");
        }
      }
    }
  }

  /**
   * Удаление пользователя по ID
   *
   * @return true если пользователь был удален
   */
  public boolean deleteUser(int id) throws SQLException {
    String sql = "DELETE FROM users WHERE id = ?";

    try (Connection conn = DbConnectionManager.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, id);

      int deletedRows = stmt.executeUpdate();
      return deletedRows > 0;
    }
  }

  /**
   * Подсчет количества пользователей
   */
  public int countUsers() throws SQLException {
    String sql = "SELECT COUNT(*) FROM users";

    try (Connection conn = DbConnectionManager.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

      if (rs.next()) {
        return rs.getInt(1);
      }
      return 0;
    }
  }

  /**
   * Вспомогательный метод для маппинга строки ResultSet в Map
   *
   * В реальных проектах используют:
   * - Entity классы (User, Booking)
   * - ORM маппинг (Hibernate, JPA)
   * - RowMapper (Spring JDBC)
   */
  private Map<String, Object> mapRowToUser(ResultSet rs) throws SQLException {
    Map<String, Object> user = new HashMap<>();

    /*
     * Методы чтения из ResultSet:
     * - getInt(), getLong() - целые числа
     * - getString() - строки
     * - getDate() - java.sql.Date (только дата)
     * - getTimestamp() - java.sql.Timestamp (дата + время)
     * - getBigDecimal() - точные десятичные числа (деньги!)
     * - getBoolean() - булевы значения
     *
     * Можно читать по имени колонки или по индексу (с 1)
     */
    user.put("id", rs.getInt("id"));
    user.put("email", rs.getString("email"));
    user.put("first_name", rs.getString("first_name"));
    user.put("last_name", rs.getString("last_name"));
    user.put("created_at", rs.getTimestamp("created_at"));

    return user;
  }
}
