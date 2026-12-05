package ru.nto.guestmanagement.mobile.task.a3

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.model.PassScreenState
import ru.nto.guestmanagement.mobile.ui.TestIds

@Composable
fun PassLoadControls(
    state: PassScreenState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        is PassScreenState.InitialLoading -> {
            CircularProgressIndicator(
                modifier = Modifier
                    .testTag(TestIds.PASS_LOADING)
                    .padding(16.dp),
            )
        }

        is PassScreenState.InitialError -> {
            Column(modifier = modifier.padding(16.dp)) {
                Text(
                    text = state.message,
                    modifier = Modifier.testTag(TestIds.PASS_ERROR),
                )
                Spacer(Modifier.padding(top = 8.dp))
                Button(
                    onClick = onRetry,
                    modifier = Modifier.testTag(TestIds.PASS_RETRY),
                ) {
                    Text("Повторить")
                }
            }
        }

        is PassScreenState.Content -> {
            Column(
                modifier = modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (state.isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .testTag(TestIds.PASS_LOADING)
                                .padding(end = 8.dp),
                        )
                    }
                    Button(
                        onClick = onRefresh,
                        enabled = !state.isRefreshing,
                        modifier = Modifier.testTag(TestIds.PASS_REFRESH),
                    ) {
                        Text("Обновить")
                    }
                }
                if (state.isOffline && !state.isRefreshing) {
                    Text(
                        text = "Нет связи",
                        modifier = Modifier
                            .testTag(TestIds.PASS_OFFLINE)
                            .padding(top = 8.dp),
                    )
                }
            }
        }
    }
}