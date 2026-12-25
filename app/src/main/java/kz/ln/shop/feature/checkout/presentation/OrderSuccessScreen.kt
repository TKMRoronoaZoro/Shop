package kz.ln.shop.feature.checkout.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun OrderSuccessScreen(
    onContinue: () -> Unit,
    viewModel: OrderSuccessViewModel = hiltViewModel()
) {
    BackHandler(onBack = onContinue)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Icon(
            Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(96.dp)
        )
        Text("Заказ оформлен!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        when (val s = state) {
            is OrderSuccessUiState.Loading -> CircularProgressIndicator()
            is OrderSuccessUiState.Error -> Text(s.message)
            is OrderSuccessUiState.Success -> {
                val o = s.order
                Text("Номер заказа: ${o.id}", style = MaterialTheme.typography.titleMedium)
                Text("Товаров: ${o.itemCount}, сумма: $" + "%.2f".format(o.total))
                Text("${o.delivery.city}, ${o.delivery.address}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Оплата: ${o.delivery.paymentMethod.label()}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
            Text("Продолжить покупки")
        }
    }
}