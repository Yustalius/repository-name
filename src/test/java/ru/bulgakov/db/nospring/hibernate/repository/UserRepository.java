package ru.bulgakov.db.nospring.hibernate.repository;

import org.hibernate.Session;
import org.hibernate.Transaction;
import ru.bulgakov.db.nospring.hibernate.entity.HibernateUserEntity;
import ru.bulgakov.db.nospring.hibernate.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

/**
 * Repository для работы с User через Hibernate
 *
 * REPOSITORY PATTERN:
 * - Инкапсулирует логику доступа к данным
 * - Предоставляет объектно-ориентированный интерфейс
 * - Скрывает детали ORM от бизнес-логики
 *
 * СРАВНЕНИЕ ПОДХОДОВ:
 *
 * JDBC:
 *   String sql = "SELECT * FROM users WHERE id = ?";
 *   PreparedStatement ps = conn.prepareStatement(sql);
 *   ps.setInt(1, id);
 *   ResultSet rs = ps.executeQuery();
 *   // ручной маппинг...
 *
 * Spring JDBC:
 *   return jdbcTemplate.queryForObject(sql, rowMapper, id);
 *
 * Hibernate:
 *   return session.get(User.class, id);  // Одна строка!
 *
 * Hibernate генерирует SQL автоматически на основе Entity аннотаций.
 */
public class UserRepository {

    /**
     * Найти пользователя по ID
     *
     * session.get() vs session.find():
     * - get(): возвращает null если не найдено
     * - find(): то же самое (JPA метод)
     *
     * Hibernate автоматически генерирует:
     * SELECT id, email, first_name, last_name, created_at FROM users WHERE id = ?
     */
    public Optional<HibernateUserEntity> findById(Integer id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            HibernateUserEntity user = session.get(HibernateUserEntity.class, id);
            return Optional.ofNullable(user);
        }
    }

    /**
     * Найти пользователя по email
     *
     * HQL (Hibernate Query Language):
     * - Объектно-ориентированный язык запросов
     * - Работает с Entity классами, не с таблицами
     * - "FROM HibernateUserEntity" вместо "FROM users"
     * - "u.email" вместо "users.email"
     */
    public Optional<HibernateUserEntity> findByEmail(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            /*
             * createQuery():
             * - Первый аргумент: HQL запрос
             * - Второй аргумент: класс результата (типобезопасность)
             *
             * setParameter():
             * - Именованные параметры (:email) безопаснее позиционных (?)
             * - Автоматическая защита от SQL-инъекций
             */
            HibernateUserEntity user = session.createQuery(
                            "FROM HibernateUserEntity u WHERE u.email = :email",
                            HibernateUserEntity.class)
                    .setParameter("email", email)
                    .uniqueResult();  // ожидаем 0 или 1 результат

            return Optional.ofNullable(user);
        }
    }

    /**
     * Получить всех пользователей
     *
     * HQL "FROM HibernateUserEntity" эквивалентен SQL "SELECT * FROM users"
     */
    public List<HibernateUserEntity> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "FROM HibernateUserEntity ORDER BY id",
                            HibernateUserEntity.class)
                    .list();
        }
    }

    /**
     * Сохранить нового пользователя
     *
     * session.persist():
     * - Добавляет entity в persistence context
     * - INSERT выполняется при commit транзакции
     * - ID заполняется автоматически после persist (IDENTITY strategy)
     *
     * ВАЖНО: Все изменения данных должны быть в транзакции!
     */
    public HibernateUserEntity save(HibernateUserEntity user) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            session.persist(user);  // INSERT

            transaction.commit();
            return user;  // ID уже заполнен!
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    /**
     * Обновить пользователя
     *
     * session.merge():
     * - Копирует состояние detached entity в persistent entity
     * - Выполняет UPDATE при commit
     */
    public HibernateUserEntity update(HibernateUserEntity user) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            HibernateUserEntity merged = session.merge(user);  // UPDATE

            transaction.commit();
            return merged;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    /**
     * Удалить пользователя по ID
     *
     * Сначала загружаем entity, потом удаляем.
     * session.remove() требует managed entity.
     */
    public boolean deleteById(Integer id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            HibernateUserEntity user = session.get(HibernateUserEntity.class, id);
            if (user != null) {
                session.remove(user);  // DELETE
                transaction.commit();
                return true;
            }

            transaction.commit();
            return false;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    /**
     * Подсчитать количество пользователей
     *
     * HQL поддерживает агрегатные функции: COUNT, SUM, AVG, MIN, MAX
     */
    public long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT COUNT(u) FROM HibernateUserEntity u",
                            Long.class)
                    .uniqueResult();
        }
    }

    /**
     * Найти пользователя с бронированиями (решение N+1 проблемы)
     *
     * JOIN FETCH загружает связанные entity одним запросом,
     * а не отдельным запросом для каждого бронирования.
     *
     * Без FETCH: 1 запрос на user + N запросов на bookings (N+1 проблема)
     * С FETCH: 1 запрос с JOIN
     */
    public Optional<HibernateUserEntity> findByIdWithBookings(Integer id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            HibernateUserEntity user = session.createQuery(
                            "FROM HibernateUserEntity u " +
                                    "LEFT JOIN FETCH u.bookings " +
                                    "WHERE u.id = :id",
                            HibernateUserEntity.class)
                    .setParameter("id", id)
                    .uniqueResult();

            return Optional.ofNullable(user);
        }
    }
}
