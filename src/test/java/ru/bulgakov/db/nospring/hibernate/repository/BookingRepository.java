package ru.bulgakov.db.nospring.hibernate.repository;

import org.hibernate.Session;
import org.hibernate.Transaction;
import ru.bulgakov.db.nospring.hibernate.entity.BookingStatus;
import ru.bulgakov.db.nospring.hibernate.entity.HibernateBookingEntity;
import ru.bulgakov.db.nospring.hibernate.entity.HibernateUserEntity;
import ru.bulgakov.db.nospring.hibernate.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

/**
 * Repository для работы с Booking через Hibernate
 *
 * Демонстрирует:
 * - Работу со связанными Entity (ManyToOne)
 * - Различные типы HQL запросов
 * - Bulk UPDATE операции
 */
public class BookingRepository {

    /**
     * Найти бронирование по ID
     */
    public Optional<HibernateBookingEntity> findById(Integer id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            HibernateBookingEntity booking = session.get(HibernateBookingEntity.class, id);
            return Optional.ofNullable(booking);
        }
    }

    /**
     * Найти бронирование по ID с загрузкой User
     *
     * JOIN FETCH решает проблему LazyInitializationException:
     * Без FETCH при обращении к booking.getUser() после закрытия сессии
     * будет ошибка, так как user загружается лениво.
     */
    public Optional<HibernateBookingEntity> findByIdWithUser(Integer id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            HibernateBookingEntity booking = session.createQuery(
                            "FROM HibernateBookingEntity b " +
                                    "JOIN FETCH b.user " +
                                    "WHERE b.id = :id",
                            HibernateBookingEntity.class)
                    .setParameter("id", id)
                    .uniqueResult();

            return Optional.ofNullable(booking);
        }
    }

    /**
     * Найти все бронирования пользователя
     */
    public List<HibernateBookingEntity> findByUserId(Integer userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "FROM HibernateBookingEntity b " +
                                    "WHERE b.user.id = :userId " +
                                    "ORDER BY b.checkIn DESC",
                            HibernateBookingEntity.class)
                    .setParameter("userId", userId)
                    .list();
        }
    }

    /**
     * Найти бронирования по статусу
     *
     * Enum параметры работают автоматически благодаря @Enumerated
     */
    public List<HibernateBookingEntity> findByStatus(BookingStatus status) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "FROM HibernateBookingEntity b " +
                                    "WHERE b.status = :status " +
                                    "ORDER BY b.checkIn",
                            HibernateBookingEntity.class)
                    .setParameter("status", status)
                    .list();
        }
    }

    /**
     * Сохранить новое бронирование
     *
     * ВАЖНО: User должен быть уже сохранен в БД (иметь ID),
     * иначе будет TransientObjectException
     */
    public HibernateBookingEntity save(HibernateBookingEntity booking) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            session.persist(booking);

            transaction.commit();
            return booking;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    /**
     * Создать бронирование для пользователя
     *
     * Загружает User из БД и связывает с Booking
     */
    public HibernateBookingEntity createForUser(Integer userId, HibernateBookingEntity booking) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            // Загружаем User (getReference не делает SELECT, только создает proxy)
            HibernateUserEntity user = session.getReference(HibernateUserEntity.class, userId);
            booking.setUser(user);

            session.persist(booking);

            transaction.commit();
            return booking;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    /**
     * Обновить статус бронирования
     *
     * Два способа:
     * 1. Загрузить entity, изменить, сохранить (ниже)
     * 2. Bulk UPDATE через HQL (метод updateStatusBulk)
     */
    public boolean updateStatus(Integer bookingId, BookingStatus newStatus) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            HibernateBookingEntity booking = session.get(HibernateBookingEntity.class, bookingId);
            if (booking != null) {
                booking.setStatus(newStatus);
                // Не нужен явный save/update - Hibernate отслеживает изменения
                // managed entity и автоматически синхронизирует при commit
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
     * Bulk UPDATE через HQL
     *
     * executeUpdate() - для UPDATE/DELETE запросов
     * Возвращает количество затронутых строк
     *
     * Преимущество: один SQL запрос вместо загрузки всех entity
     */
    public int updateStatusBulk(BookingStatus oldStatus, BookingStatus newStatus) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            int updatedCount = session.createMutationQuery(
                            "UPDATE HibernateBookingEntity b " +
                                    "SET b.status = :newStatus " +
                                    "WHERE b.status = :oldStatus")
                    .setParameter("newStatus", newStatus)
                    .setParameter("oldStatus", oldStatus)
                    .executeUpdate();

            transaction.commit();
            return updatedCount;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    /**
     * Удалить бронирование по ID
     */
    public boolean deleteById(Integer id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            HibernateBookingEntity booking = session.get(HibernateBookingEntity.class, id);
            if (booking != null) {
                session.remove(booking);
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
     * Подсчитать бронирования пользователя
     */
    public long countByUserId(Integer userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT COUNT(b) FROM HibernateBookingEntity b " +
                                    "WHERE b.user.id = :userId",
                            Long.class)
                    .setParameter("userId", userId)
                    .uniqueResult();
        }
    }

    /**
     * Native SQL запрос (когда HQL недостаточно)
     *
     * Иногда нужен чистый SQL:
     * - Специфичные функции БД
     * - Сложные запросы
     * - Оптимизация производительности
     */
    public List<HibernateBookingEntity> findByHotelNameNative(String hotelName) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createNativeQuery(
                            "SELECT * FROM bookings WHERE hotel_name LIKE :name",
                            HibernateBookingEntity.class)
                    .setParameter("name", "%" + hotelName + "%")
                    .list();
        }
    }
}
