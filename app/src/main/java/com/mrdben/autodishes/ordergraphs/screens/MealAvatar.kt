package com.mrdben.autodishes.ordergraphs.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage
import com.mrdben.autodishes.R
import com.mrdben.autodishes.ordergraphs.data.MealType

@Composable
internal fun MealAvatar(mealType: MealType, orderId: String, size: Dp) {
    val resource = mealAvatarResource(mealType, orderId)
    if (resource != null) {
        AsyncImage(
            model = resource,
            contentDescription = null,
            modifier = Modifier.size(size),
            contentScale = ContentScale.Fit
        )
    } else {
        Surface(
            modifier = Modifier.size(size),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = null,
                    modifier = Modifier.size(size * 0.5f)
                )
            }
        }
    }
}

@DrawableRes
private fun mealAvatarResource(mealType: MealType, orderId: String): Int? {
    // 同一条用餐记录在列表和详情中使用相同的头像。
    val useSecond = (orderId.hashCode() and 1) == 1
    return when (mealType) {
        MealType.BREAKFAST -> if (useSecond) R.drawable.meal_avatar_breakfast_2 else R.drawable.meal_avatar_breakfast
        MealType.LUNCH -> if (useSecond) R.drawable.meal_avatar_lunch_2 else R.drawable.meal_avatar_lunch
        MealType.DINNER -> if (useSecond) R.drawable.meal_avatar_dinner_2 else R.drawable.meal_avatar_dinner
        MealType.SNACK -> if (useSecond) R.drawable.meal_avatar_snack_2 else R.drawable.meal_avatar_snack
        MealType.UNKNOWN -> null
    }
}
