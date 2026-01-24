package ru.bulgakov.db.nospring.hibernate.entity;

/**
 * Enum для статуса бронирования
 *
 * В Hibernate enum можно маппить двумя способами:
 *
 * 1. @Enumerated(EnumType.ORDINAL) - хранится числовой индекс (0, 1, 2...)
 *    ❌ Опасно! При изменении порядка enum данные станут некорректными
 *
 * 2. @Enumerated(EnumType.STRING) - хранится имя константы ("PENDING", "CONFIRMED"...)
 *    ✅ Безопасно! Читаемо в БД, устойчиво к изменениям порядка
 *
 * Мы используем EnumType.STRING
 */
public enum BookingStatus {

    /**
     * Бронирование ожидает подтверждения
     */
    PENDING,

    /**
     * Бронирование подтверждено
     */
    CONFIRMED,

    /**
     * Бронирование отменено
     */
    CANCELLED
}
