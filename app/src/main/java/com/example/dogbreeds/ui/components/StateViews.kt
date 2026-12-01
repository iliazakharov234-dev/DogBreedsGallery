package com.example.dogbreeds.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Загружаем породы…",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    StateMessage(
        icon = Icons.Default.CloudOff,
        title = "Не удалось загрузить данные",
        message = message,
        modifier = modifier
    ) {
        Button(onClick = onRetry) {
            Text("Повторить")
        }
    }
}

@Composable
fun EmptyState(
    isSearchResult: Boolean,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    StateMessage(
        icon = if (isSearchResult) Icons.Default.SearchOff else Icons.Default.Pets,
        title = if (isSearchResult) "Ничего не найдено" else "Список пород пуст",
        message = if (isSearchResult) {
            "Попробуйте изменить запрос или очистить поле поиска."
        } else {
            "Потяните список вниз, чтобы загрузить породы."
        },
        modifier = modifier
    ) {
        TextButton(onClick = onAction) {
            Text(if (isSearchResult) "Сбросить поиск" else "Обновить")
        }
    }
}

@Composable
fun FavoritesEmptyState(
    onBrowse: () -> Unit,
    modifier: Modifier = Modifier
) {
    StateMessage(
        icon = Icons.Default.Pets,
        title = "Нет избранных пород",
        message = "Откройте породу и нажмите на сердечко, чтобы сохранить её здесь.",
        modifier = modifier
    ) {
        Button(onClick = onBrowse) {
            Text("К каталогу")
        }
    }
}

@Composable
private fun StateMessage(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        action()
    }
}
