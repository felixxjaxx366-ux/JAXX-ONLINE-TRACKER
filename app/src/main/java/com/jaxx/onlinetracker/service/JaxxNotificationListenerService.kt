package com.jaxx.onlinetracker.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.jaxx.onlinetracker.JaxxApplication
import com.jaxx.onlinetracker.data.model.ContactStatus
import com.jaxx.onlinetracker.data.model.EventSource
import com.jaxx.onlinetracker.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Serviço opcional de escuta de notificações públicas do sistema Android.
 *
 * Princípios de privacidade aplicados:
 * - Ativado apenas com consentimento explícito do utilizador nas definições do Android.
 * - Ignora completamente o conteúdo/texto privado das mensagens (Notification.EXTRA_TEXT).
 * - Regista apenas data, hora e pacote autorizado quando o título público da notificação
 *   corresponde ao nome ou alias de um contacto com acompanhamento ativo.
 * - Não acede a APIs não oficiais nem contorna a privacidade do WhatsApp.
 */
class JaxxNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return

        val app = applicationContext as? JaxxApplication ?: return
        val packageName = sbn.packageName ?: return
        val notification = sbn.notification ?: return

        // Ignorar notificações de grupo agregadas e contínuas
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return
        if ((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return

        // Apenas o título público é comparado — o corpo da mensagem NÃO é lido nem guardado
        val publicTitle = notification.extras
            ?.getCharSequence(Notification.EXTRA_TITLE)
            ?.toString()
            ?.trim()
            .orEmpty()

        if (publicTitle.isEmpty()) return

        serviceScope.launch {
            val prefs = app.repository.getPreferencesOnce()
            val allowedPackages = prefs.authorizedPackagesSet()
            if (packageName !in allowedPackages) return@launch

            val tracked = app.repository.getTrackedContactsOnce()
            val normalizedTitle = publicTitle.lowercase()

            val matched = tracked.firstOrNull { contact ->
                val nameMatch = contact.displayName.trim().lowercase() == normalizedTitle
                val alias = contact.matchAlias.trim().lowercase()
                val aliasMatch = alias.isNotEmpty() && alias == normalizedTitle
                nameMatch || aliasMatch
            } ?: return@launch

            val occurredAt = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis()
            app.repository.recordObservedEvent(
                contactId = matched.id,
                status = ContactStatus.OBSERVED_ACTIVITY,
                source = EventSource.AUTHORIZED_NOTIFICATION,
                sourcePackage = packageName,
                note = "Evento de notificação autorizada (conteúdo não armazenado)",
                occurredAt = occurredAt
            )

            if (matched.alertsEnabled) {
                NotificationHelper.showObservedEventNotification(
                    context = applicationContext,
                    prefs = prefs,
                    contactName = matched.displayName,
                    sourceLabel = EventSource.AUTHORIZED_NOTIFICATION.labelPt,
                    occurredAtMillis = occurredAt
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
