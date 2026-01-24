package ru.bulgakov.db.nospring.hibernate.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import ru.bulgakov.db.nospring.hibernate.entity.HibernateBookingEntity;
import ru.bulgakov.db.nospring.hibernate.entity.HibernateUserEntity;

/**
 * Утилита для конфигурации Hibernate SessionFactory
 *
 * HIBERNATE vs JDBC/Spring JDBC:
 *
 * JDBC:
 * - Работаем с SQL напрямую
 * - Ручной маппинг ResultSet -> Object
 * - Ручное управление транзакциями
 *
 * Spring JDBC:
 * - SQL напрямую, но с удобным API
 * - RowMapper для маппинга
 * - Упрощенное управление ресурсами
 *
 * Hibernate (ORM):
 * - Работаем с объектами, НЕ с SQL
 * - Автоматический маппинг Object <-> Table
 * - Автоматическая генерация SQL
 * - Кэширование, ленивая загрузка
 * - HQL/JPQL вместо SQL (но SQL тоже можно)
 *
 * Ключевые понятия Hibernate:
 * - SessionFactory: фабрика сессий (создается один раз)
 * - Session: единица работы с БД (аналог Connection)
 * - Transaction: управление транзакциями
 * - Entity: объект, который маппится на таблицу
 */
public final class HibernateUtil {

    private static SessionFactory sessionFactory;

    private HibernateUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Получение SessionFactory (Singleton)
     *
     * SessionFactory - тяжелый объект, создается ОДИН раз при старте приложения.
     * Потокобезопасен, можно использовать из нескольких потоков.
     */
    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            sessionFactory = buildSessionFactory();
        }
        return sessionFactory;
    }

    /**
     * Построение SessionFactory программно (без hibernate.cfg.xml)
     *
     * В реальных проектах конфигурация обычно:
     * - hibernate.cfg.xml
     * - persistence.xml (JPA)
     * - Spring Boot application.properties
     */
    private static SessionFactory buildSessionFactory() {
        Configuration configuration = new Configuration();

        // Настройки подключения к БД
        configuration.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        configuration.setProperty("hibernate.connection.url", "jdbc:postgresql://localhost:5432/booking_db");
        configuration.setProperty("hibernate.connection.username", "test_user");
        configuration.setProperty("hibernate.connection.password", "test_pass");

        // Диалект PostgreSQL - указывает Hibernate особенности синтаксиса SQL
        configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");

        // Показывать SQL в консоли (для обучения)
        configuration.setProperty("hibernate.show_sql", "true");
        configuration.setProperty("hibernate.format_sql", "true");

        // Не менять схему БД автоматически (validate - только проверка)
        // Варианты: validate, update, create, create-drop
        configuration.setProperty("hibernate.hbm2ddl.auto", "validate");

        // Регистрация Entity классов
        configuration.addAnnotatedClass(HibernateUserEntity.class);
        configuration.addAnnotatedClass(HibernateBookingEntity.class);

        return configuration.buildSessionFactory();
    }

    /**
     * Закрытие SessionFactory
     * Вызывается при завершении приложения
     */
    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }

    /**
     * Проверка доступности БД
     */
    public static boolean isDatabaseAvailable() {
        try {
            getSessionFactory().openSession().close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
