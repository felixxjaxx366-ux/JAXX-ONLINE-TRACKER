package com.jaxx.onlinetracker.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.jaxx.onlinetracker.data.model.ContactStatus
import com.jaxx.onlinetracker.ui.theme.JaxxNeonPurpleBright
import com.jaxx.onlinetracker.ui.theme.JaxxTextMuted
import com.jaxx.onlinetracker.ui.theme.JaxxWarningAmber

@Composable
fun StatusText(status: ContactStatus) {
    val color = when (status) {
        ContactStatus.UNKNOWN -> JaxxWarningAmber
        ContactStatus.OBSERVED_ACTIVITY -> JaxxNeonPurpleBright
        ContactStatus.OBSERVED_INACTIVE -> JaxxTextMuted
    }
    Text(
        text = status.labelPt,
        style = MaterialTheme.typography.labelMedium.copy(color = color)
    )
}
