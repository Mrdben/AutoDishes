package com.mrdben.autodishes.dishgraphs.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mrdben.autodishes.dishgraphs.data.Dish
import com.mrdben.autodishes.dishgraphs.data.getDisplayName
import com.mrdben.autodishes.dishgraphs.data.ingredientsString

@Composable
fun DishListItem(
    dish: Dish,
    compact: Boolean = false,
    checked: Boolean = false,
    onCheckedChange: ((Boolean) -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val detailColor = if (checked) colorScheme.onSecondaryContainer else colorScheme.onSurfaceVariant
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
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(
                    start = 18.dp,
                    end = if (onCheckedChange != null) 8.dp else 18.dp,
                    top = if (compact) 12.dp else 18.dp,
                    bottom = if (compact) 12.dp else 18.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (compact) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val categoryMaxWidth = maxWidth * 0.5f
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DishItemName(dish.name, Modifier.weight(1f))
                            DishCategoryBadge(
                                dish,
                                Modifier.widthIn(max = categoryMaxWidth),
                                maxLines = 2,
                                onSelectedCard = checked
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DishItemName(dish.name, Modifier.weight(1f))
                        FavoriteStars(dish.favoriteLevel, 16)
                    }
                    DishCategoryBadge(dish, Modifier.widthIn(max = 260.dp), onSelectedCard = checked)
                    if (dish.taste.isNotBlank()) {
                        Text(
                            text = "口味 · ${dish.taste}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = detailColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "原料 · ${ingredientsString(dish.ingredients, showCategory = false)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = detailColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (onCheckedChange != null) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .semantics { contentDescription = "选择${dish.name}" }
                )
            }
        }
    }
}

@Composable
private fun DishItemName(name: String, modifier: Modifier) {
    Text(
        text = name,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun DishCategoryBadge(dish: Dish, modifier: Modifier, onSelectedCard: Boolean, maxLines: Int = 1) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (onSelectedCard) colorScheme.surface else colorScheme.secondaryContainer,
        contentColor = if (onSelectedCard) colorScheme.onSurface else colorScheme.onSecondaryContainer
    ) {
        Text(
            text = "${dish.cuisine.getDisplayName()} · ${dish.type.getDisplayName()}",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelLarge,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}
