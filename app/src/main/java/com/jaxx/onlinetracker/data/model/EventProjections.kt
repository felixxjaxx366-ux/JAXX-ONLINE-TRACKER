package com.jaxx.onlinetracker.data.model

import androidx.room.ColumnInfo
import androidx.room.Embedded

/**
 * Projeção de leitura que associa um evento ao nome e número do contacto correspondente.
 */
data class ActivityEventWithContact(
    @Embedded
    val event: ActivityEventEntity,

    @ColumnInfo(name = "contact_name")
    val contactName: String,

    @ColumnInfo(name = "contact_phone")
    val contactPhone: String
)

/**
 * Contagem diária retornada pelo Room para gráficos reais.
 */
data class DailyEventCount(
    @ColumnInfo(name = "day_key")
    val dayKey: String,

    @ColumnInfo(name = "event_count")
    val eventCount: Int
)

/**
 * Distribuição horária (00..23) retornada pelo Room para estatísticas.
 */
data class HourlyEventCount(
    @ColumnInfo(name = "hour_of_day")
    val hourOfDay: Int,

    @ColumnInfo(name = "event_count")
    val eventCount: Int
)
