package kz.ln.shop.feature.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkInfo
import androidx.work.WorkManager
import coil3.compose.AsyncImage
import kz.ln.shop.feature.auth.domain.model.User
import kz.ln.shop.feature.catalog.data.sync.CatalogSync
import kz.ln.shop.feature.checkout.domain.model.Order
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ProfileScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val syncInfos by WorkManager.getInstance(context)
        .getWorkInfosForUniqueWorkFlow(CatalogSync.NOW_NAME)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val syncText = when (syncInfos.firstOrNull()?.state) {
        WorkInfo.State.ENQUEUED -> "Ждёт сети…"
        WorkInfo.State.RUNNING -> "Синхронизация…"
        WorkInfo.State.SUCCEEDED -> "Каталог обновлён"
        WorkInfo.State.FAILED -> "Не удалось обновить"
        else -> ""
    }

    when (val current = state) {
        is ProfileUiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is ProfileUiState.Error -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(current.message)
                Button(onClick = viewModel::load) { Text("Повторить") }
            }
        }

        is ProfileUiState.Success -> {
            ProfileContent(
                user = current.user,
                orders = orders,
                syncText = syncText,
                onRefresh = viewModel::load,
                onSyncNow = { CatalogSync.syncNow(context) },
                onLogout = viewModel::logout
            )
        }
    }
}

private val dateFormatter = DateTimeFormatter
    .ofPattern("dd.MM.yyyy HH:mm")
    .withZone(ZoneId.systemDefault())

@Composable
private fun ProfileContent(
    user: User,
    orders: List<Order>,
    syncText: String,
    onRefresh: () -> Unit,
    onSyncNow: () -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AsyncImage(
                model = user.avatarUrl,
                contentDescription = user.fullName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    user.fullName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text("@" + user.username, color = MaterialTheme.colorScheme.primary)
                Text(user.email, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onRefresh,
                    modifier = Modifier.weight(1f)
                ) { Text("Обновить") }
                Button(onClick = onLogout, modifier = Modifier.weight(1f)) { Text("Выйти") }
            }
        }
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                OutlinedButton(onClick = onSyncNow, modifier = Modifier.fillMaxWidth()) {
                    Text("Обновить каталог")
                }
                if (syncText.isNotEmpty()) {
                    Text(
                        syncText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            Text(
                "Мои заказы",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }

        if (orders.isEmpty()) {
            item {
                Text("Заказов пока нет", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(orders, key = { it.id }) { order ->
                OrderRow(order)
            }
        }
    }
}

@Composable
private fun OrderRow(order: Order) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Заказ №${order.id}", style = MaterialTheme.typography.titleSmall)
                Text(
                    dateFormatter.format(Instant.ofEpochMilli(order.createdAt)) + ", ${order.itemCount} шт.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                "$" + "%.2f".format(order.total),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}