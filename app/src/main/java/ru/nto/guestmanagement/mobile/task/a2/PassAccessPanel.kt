package ru.nto.guestmanagement.mobile.task.a2

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.data.TimeProvider
import ru.nto.guestmanagement.mobile.model.PassData
import ru.nto.guestmanagement.mobile.model.PassStatus
import ru.nto.guestmanagement.mobile.ui.PassQr
import ru.nto.guestmanagement.mobile.ui.statusColor
import androidx.compose.ui.res.colorResource
import ru.nto.guestmanagement.mobile.R

@Composable
fun PassAccessPanel(data: PassData, timeProvider: TimeProvider, modifier: Modifier = Modifier) {
    val now = timeProvider.now()
    val status = calculatePassStatus(data.pass, data.scans, now)

    val statusColor = when (status) {
        PassStatus.ACTIVE -> colorResource(R.color.status_active)
        PassStatus.NOT_STARTED -> colorResource(R.color.status_not_started)
        PassStatus.EXPIRED -> colorResource(R.color.status_expired)
        PassStatus.EXHAUSTED -> colorResource(R.color.status_exhausted)
        PassStatus.BLOCKED -> colorResource(R.color.status_blocked)
    }

    val statusText = when (status) {
        PassStatus.ACTIVE -> "Активен"
        PassStatus.NOT_STARTED -> "Ещё не действует"
        PassStatus.EXPIRED -> "Истёк"
        PassStatus.EXHAUSTED -> "Лимит проходов исчерпан"
        PassStatus.BLOCKED -> "Заблокирован"
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = statusText,
                color = statusColor,
                modifier = Modifier
                    .testTag("pass_status")
                    .statusColor(statusColor)
            )

            if (status == PassStatus.ACTIVE) {
                PassQr(content = data.pass.qrCode)
            } else {
                Text(
                    text = "QR-код недоступен",
                    modifier = Modifier.testTag("pass_qr_hidden")
                )
            }
        }
    }
}