package com.mrdben.autodishes.ordergraphs.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mrdben.autodishes.MyApplication
import com.mrdben.autodishes.dishgraphs.data.Dish
import com.mrdben.autodishes.dishgraphs.data.IngredientCategory
import com.mrdben.autodishes.dishgraphs.data.getDisplayName
import com.mrdben.autodishes.dishgraphs.screens.DishListItem
import com.mrdben.autodishes.familygraphs.data.Elder
import com.mrdben.autodishes.familygraphs.screens.ElderListItem
import com.mrdben.autodishes.ordergraphs.data.Order
import com.mrdben.autodishes.ordergraphs.data.getDisplayName
import com.mrdben.autodishes.ordergraphs.viewmodel.OrderViewModel
import com.mrdben.autodishes.utils.DialogType
import com.mrdben.autodishes.utils.MessageDialog
import com.mrdben.autodishes.utils.utcToLocalTime
import kotlinx.coroutines.launch

private enum class OrderDetailSection {
    SUMMARY, PEOPLE, DISHES, SHOPPING, RECORD_INFO
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    orderId: String,
    onBackClick: () -> Unit,
    onElderClick: (String) -> Unit,
    onDishClick: (String) -> Unit,
    onViewOrderList: () -> Unit,
    onOneMoreOrder: (String) -> Unit,
    viewModel: OrderViewModel = viewModel(factory = MyApplication.Factory)
) {
    val currentOrders by viewModel.currentOrderList.collectAsStateWithLifecycle()
    val order = currentOrders.firstOrNull { it.orderId == orderId } ?: viewModel.getOrderById(orderId)
    var showDeleteConfirm by rememberSaveable(orderId) { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("用餐详情") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            if (order != null) {
                OrderBottomActions(
                    onOneMoreOrder = { onOneMoreOrder(orderId) },
                    onDelete = { showDeleteConfirm = true },
                    onViewOrderList = onViewOrderList
                )
            }
        }
    ) { innerPadding ->
        if (order == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    OrderSecondaryText("用餐记录暂不可用")
                    TextButton(onClick = onViewOrderList) { Text("返回列表") }
                }
            }
        } else {
            OrderDetailContent(
                order = order,
                viewModel = viewModel,
                onElderClick = onElderClick,
                onDishClick = onDishClick,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (showDeleteConfirm && order != null) {
        MessageDialog(
            title = "确认删除",
            message = "确定删除这条用餐记录吗？\n"
                + "\n用餐时间：${localOrderTime(order.mealTime).substringBeforeLast(':')}"
                + "\n类别：${order.mealType.getDisplayName()}"
                + "\n用餐人：${viewModel.getElderNameList(order.elderIds).joinToString("、").ifBlank { "无" }}"
                + "\n菜品：${viewModel.getDishNameList(order.dishIds).joinToString("、").ifBlank { "无" }}",
            type = DialogType.WARNING,
            onConfirm = {
                showDeleteConfirm = false
                viewModel.removeOrderById(orderId)
                onBackClick()
            },
            onDismiss = { showDeleteConfirm = false },
            showDismiss = true
        )
    }
}

@Composable
private fun OrderDetailContent(
    order: Order,
    viewModel: OrderViewModel,
    onElderClick: (String) -> Unit,
    onDishClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val shoppingList = viewModel.generateShoppingList(order)
    var showRecordInfo by rememberSaveable(order.orderId) { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(OrderDetailSection.entries, key = { it.name }) { section ->
            when (section) {
                OrderDetailSection.SUMMARY -> OrderSummaryCard(order, shoppingList.size) { target ->
                    scope.launch { listState.animateScrollToItem(target.ordinal) }
                }
                OrderDetailSection.PEOPLE -> OrderPeopleSection(
                    people = order.elderIds.map(viewModel::getElderById),
                    onElderClick = onElderClick
                )
                OrderDetailSection.DISHES -> OrderDishesSection(
                    dishes = order.dishIds.map(viewModel::getDishById),
                    onDishClick = onDishClick
                )
                OrderDetailSection.SHOPPING -> OrderShoppingSection(shoppingList)
                OrderDetailSection.RECORD_INFO -> {
                    Column {
                        TextButton(onClick = { showRecordInfo = !showRecordInfo }) {
                            Text(if (showRecordInfo) "收起记录信息" else "查看记录信息")
                        }
                        if (showRecordInfo) {
                            OrderDetailCard {
                                OrderRecordField("用餐编号", order.orderId)
                                OrderRecordField("用户编号", order.userId.toString())
                                OrderRecordField("创建时间", localOrderTime(order.createdAt))
                                OrderRecordField("修改时间", localOrderTime(order.updatedAt))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrderSummaryCard(
    order: Order,
    shoppingCount: Int,
    onSectionClick: (OrderDetailSection) -> Unit
) {
    OrderDetailCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MealAvatar(mealType = order.mealType, orderId = order.orderId, size = 64.dp)
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = localOrderTime(order.mealTime).substringBeforeLast(':'),
                    modifier = Modifier.align(Alignment.CenterVertically),
                    style = MaterialTheme.typography.titleLarge
                )
                Surface(
                    modifier = Modifier.align(Alignment.CenterVertically),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Text(
                        text = order.mealType.getDisplayName(),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { onSectionClick(OrderDetailSection.PEOPLE) }) {
                Text("${order.elderIds.size} 人用餐")
            }
            TextButton(onClick = { onSectionClick(OrderDetailSection.DISHES) }) {
                Text("${order.dishIds.size} 道菜")
            }
            TextButton(onClick = { onSectionClick(OrderDetailSection.SHOPPING) }) {
                Text("采购 ${shoppingCount} 项")
            }
        }
    }
}

@Composable
private fun OrderPeopleSection(people: List<Elder?>, onElderClick: (String) -> Unit) {
    OrderDetailCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
        OrderSectionHeading("用餐人", "${people.size} 人")
        if (people.isEmpty()) {
            OrderSecondaryText("暂无用餐人员")
        }
        people.forEach { elder ->
            if (elder == null) {
                OrderSecondaryText("成员信息暂不可用")
            } else {
                Box(
                    Modifier.fillMaxWidth().clickable(role = Role.Button) {
                        onElderClick(elder.elderId)
                    }
                ) {
                    ElderListItem(elder)
                }
            }
        }
    }
}

@Composable
private fun OrderDishesSection(dishes: List<Dish?>, onDishClick: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OrderSectionHeading("菜品明细", "${dishes.size} 道")
        if (dishes.isEmpty()) {
            OrderSecondaryText("暂无菜品")
        }
        dishes.forEach { dish ->
            if (dish == null) {
                OrderSecondaryText("菜品信息暂不可用")
            } else {
                Box(
                    Modifier.fillMaxWidth().clickable(role = Role.Button) {
                        onDishClick(dish.dishId)
                    }
                ) {
                    DishListItem(dish, compact = true)
                }
            }
        }
    }
}

@Composable
private fun OrderShoppingSection(shoppingList: List<Map<String, String>>) {
    OrderDetailCard {
        OrderSectionHeading("采购清单", "${shoppingList.size} 项")
        if (shoppingList.isEmpty()) {
            OrderSecondaryText("暂无需要采购的原料")
        }

        val itemsByCategory = shoppingList.groupBy { it["category"] }
        IngredientCategory.entries.forEach { category ->
            val categoryName = category.getDisplayName()
            val ingredients = itemsByCategory[categoryName].orEmpty()
            if (ingredients.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.semantics { heading() }
                    )
                    ingredients.forEachIndexed { index, item ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item["name"].orEmpty(),
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = listOfNotNull(item["amount"], item["unit"])
                                        .filter { it.isNotBlank() }
                                        .joinToString(" "),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.End
                                )
                            }
                            item["owner"]?.takeIf { it.isNotBlank() }?.let { sources ->
                                OrderSecondaryText(sources.replace("->", " "))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderBottomActions(
    onOneMoreOrder: () -> Unit,
    onDelete: () -> Unit,
    onViewOrderList: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = onOneMoreOrder, modifier = Modifier.fillMaxWidth()) {
                Text("再来一单", style = MaterialTheme.typography.bodyLarge)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onViewOrderList, modifier = Modifier.weight(1f)) {
                    Text("返回列表")
                }
            }
        }
    }
}

@Composable
private fun OrderDetailCard(
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
private fun OrderSectionHeading(title: String, count: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        OrderSecondaryText(count)
    }
}

@Composable
private fun OrderRecordField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OrderSecondaryText(label)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun OrderSecondaryText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun localOrderTime(value: String): String =
    runCatching { utcToLocalTime(value) }.getOrDefault("").ifBlank { "时间未记录" }
