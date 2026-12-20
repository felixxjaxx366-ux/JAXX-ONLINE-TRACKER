package com.jaxx.onlinetracker.data.model

/**
 * Origem real do evento registado na base de dados local.
 * Nunca existem origens simuladas ou artificiais.
 */
enum class EventSource(val labelPt: String) {
    AUTHORIZED_NOTIFICATION("Notificação autorizada"),
    MANUAL_ENTRY("Registo manual verificado")
}
