package com.mrdben.autodishes.familygraphs.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mrdben.autodishes.familygraphs.data.Elder
import com.mrdben.autodishes.familygraphs.data.getDisplayName

@Composable
fun ElderListItem(
    elder: Elder,
    checked: Boolean = false,
    onCheckedChange: ((Boolean) -> Unit)? = null,
) {
    val avatarNickname = elder.nickname.ifBlank { "家" }
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (checked) colorScheme.secondaryContainer else colorScheme.surface,
            contentColor = if (checked) colorScheme.onSecondaryContainer else colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(
                start = 18.dp,
                end = if (onCheckedChange != null) 8.dp else 18.dp,
                top = 18.dp,
                bottom = 18.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(if (onCheckedChange != null) 12.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = elderAvatarBackgroundColor(elder.elderId, elder.gender)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = avatarNickname,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = if (avatarNickname.length > 1) 18.sp else 24.sp,
                        color = Color.White
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = elder.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${elder.age}岁 · ${elder.gender.getDisplayName()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (checked) colorScheme.onSecondaryContainer else colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onCheckedChange != null) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    modifier = Modifier.semantics { contentDescription = "选择${elder.name}" }
                )
            }
        }
    }
}
