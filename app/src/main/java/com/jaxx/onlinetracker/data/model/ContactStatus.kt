package com.jaxx.onlinetracker.data.model

/**
 * Estado legitimamente observável de um contacto.
 * Por padrão e na ausência de fonte autorizada, o estado é sempre UNKNOWN.
 */
enum class ContactStatus(val labelPt: String) {
    UNKNOWN("Desconhecido"),
    OBSERVED_ACTIVITY("Atividade observada"),
    OBSERVED_INACTIVE("Sem atividade recente")
}
