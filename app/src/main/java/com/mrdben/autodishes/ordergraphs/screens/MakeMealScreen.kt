package com.mrdben.autodishes.ordergraphs.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.lifecycle.viewmodel.compose.viewModel
import com.mrdben.autodishes.MyApplication
import com.mrdben.autodishes.data.WorkState

import com.mrdben.autodishes.ordergraphs.data.MealType
import com.mrdben.autodishes.ordergraphs.data.Order
import com.mrdben.autodishes.ordergraphs.data.getDisplayName
import com.mrdben.autodishes.familygraphs.screens.ElderListItem
import com.mrdben.autodishes.dishgraphs.screens.DishListItem
import com.mrdben.autodishes.ordergraphs.viewmodel.MakeMealViewModel
import com.mrdben.autodishes.utils.DialogType
import com.mrdben.autodishes.utils.MessageDialog
import com.mrdben.autodishes.utils.utcToLocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MakeMealScreen(
    orderId: String = "",
    onBackClick: () -> Unit,
    onElderClick: (String) -> Unit,
    onDishClick: (String) -> Unit,
    onConfirmOrder: () -> Unit,
    onSelectElder: () -> Unit,
    onSelectDish: () -> Unit,
    onSelectDishFromTemp: () -> Unit,
    viewModel: MakeMealViewModel = viewModel(factory = MyApplication.Factory)
) {
    val newOrder by viewModel.newOrder.collectAsStateWithLifecycle()
    val workState by viewModel.workState.collectAsStateWithLifecycle()
    val selectedElders = viewModel.getSelectedElderList()
    val recipeDishes = viewModel.getSelectedDishList()
    val tempDishes = viewModel.getSelectedTempDishList()
    val selectedDishes = recipeDishes + tempDishes
    val selectedDishCount = selectedDishes.size
    var errorMessage by remember { mutableStateOf("") }
    var showWarningDialog by remember { mutableStateOf(false) }
    var showUserPromptDialog by remember { mutableStateOf(false) }

    LaunchedEffect(orderId) {
        viewModel.initialize(orderId)
    }
    when (val currentState = workState) {
        is WorkState.Success -> {
            onConfirmOrder()
        }
        is WorkState.Loading -> {
            MessageDialog(
                title = "努力工作中",
                message = "正在添加用餐记录，\n请稍后。。。",
                type = DialogType.LOADING,
                onDismiss = {},
                onConfirm = {},
                showDismiss = false
            )
        }
        is WorkState.Error -> {
            MessageDialog(
                title = "失败",
                message = currentState.message,
                type = DialogType.ERROR,
                onDismiss = {},
                onConfirm = {onConfirmOrder()},
                showDismiss = false
            )
        }
        else -> {} //loading 状态下，可以显示等待图标
    }
    // 脚手架布局（带顶部栏）
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "一起来做饭") },
                // 返回按钮
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = Color.Unspecified,
                    navigationIconContentColor = Color.Unspecified,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = Color.Unspecified
                )
            )
        },
        bottomBar = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "第 3 步 · 确认用餐  |  已选 ${selectedElders.size} 人、$selectedDishCount 道菜",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onConfirmOrder) {
                        Text("返回列表")
                    }
                    Button(
                        onClick = {
                            confirmOrder(
                                viewModel = viewModel,
                                showError = { msg ->
                                    errorMessage = msg
                                    showWarningDialog = true
                                }
                            )
                        },
                        enabled = workState !is WorkState.Loading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("保存用餐记录")
                    }
                }
            }
        }
    ) { innerPadding ->
        // 主内容区（可滚动，适配小屏幕）
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top
        ) {
            val textSize = 20.sp
            Text(
                text = "准备一顿好饭",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Text(
                text = "先选餐别和用餐人员，再选菜品并保存记录。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 20.dp)
            )
            MealStepHeader(
                step = 1,
                title = "选择餐别和用餐人员",
                detail = "已选 ${selectedElders.size} 人"
            )
            MealTypeSelectionMenu(
                newOrder = newOrder,
                viewModel = viewModel,
                textSize = textSize
            )
            Column(
                modifier = Modifier
                    .padding(horizontal = 10.dp, vertical = 2.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (selectedElders.isEmpty()) {
                    Text(
                        text = "尚未选择用餐人员",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                selectedElders.forEach { elder ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onElderClick(elder.elderId) }
                    ) {
                        ElderListItem(elder)
                    }
                }
                OutlinedButton(
                    onClick = onSelectElder,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "选择用餐人员",
                        fontSize = 18.sp,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            MealStepHeader(
                step = 2,
                title = "选择菜品",
                detail = "已选 $selectedDishCount 道菜"
            )
            Text(
                text = "来自菜谱书（${recipeDishes.size}道）",
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
            Column(
                modifier = Modifier
                    .padding(horizontal = 10.dp, vertical = 2.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (recipeDishes.isEmpty()) {
                    Text(
                        text = "尚未从菜谱书选择菜品",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                recipeDishes.forEach { dish ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDishClick(dish.dishId) }
                    ) {
                        DishListItem(dish)
                    }
                }
                OutlinedButton(
                    onClick = onSelectDish,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "从菜谱书选择",
                        fontSize = 18.sp,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Text(
                text = "来自 AI 推荐（${tempDishes.size}道）",
                modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
            Column(
                modifier = Modifier
                    .padding(horizontal = 10.dp, vertical = 2.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                tempDishes.forEach { dish ->
                    Row (
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDishClick(dish.dishId)}
                    ) {
                        DishListItem(dish)
                    }
                }
                Button(
                    onClick = {
                        val missingFields = buildList {
                            if (newOrder.mealType == MealType.UNKNOWN) add("餐别")
                            if (viewModel.getSelectedElderList().isEmpty()) add("至少一位用餐人员")
                        }
                        if (missingFields.isEmpty()) {
                            showUserPromptDialog = true
                        } else {
                            errorMessage = "请选择${missingFields.joinToString("和")}。"
                            showWarningDialog = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = "获取 AI 推荐",
                        fontSize = 18.sp,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            MealStepHeader(
                step = 3,
                title = "确认用餐",
                detail = "核对用餐信息并保存记录"
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "用餐时间 · ${utcToLocalTime(newOrder.mealTime)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (newOrder.mealType != MealType.UNKNOWN) {
                        Text(
                            text = "餐别 · ${newOrder.mealType.getDisplayName()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "用餐人员 · ${selectedElders.size} 人",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = selectedElders.joinToString("、") { it.name }
                            .ifEmpty { "尚未选择用餐人员" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "菜品 · $selectedDishCount 道",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = selectedDishes.joinToString("、") { it.name }
                            .ifEmpty { "尚未选择菜品" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
    if (showWarningDialog) {
        MessageDialog(
            title = "请补充信息",
            message = errorMessage,
            type = DialogType.INFO,
            onConfirm = { showWarningDialog = false },
            onDismiss = {},
            showDismiss = false
        )
    }
    if (showUserPromptDialog) {
        UserPromptDialog(
            onConfirm = { userPrompt ->
                viewModel.setupAIChef(userPrompt) // re-create AI only when the AI button is clicked. Let screen page decide when to refresh it
                onSelectDishFromTemp()
                showUserPromptDialog = false
            },
            onDismiss = {showUserPromptDialog = false}
        )
    }
}

@Composable
private fun MealStepHeader(step: Int, title: String, detail: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(
                text = step.toString(),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        Column {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealTypeSelectionMenu (
    newOrder: (Order?),
    viewModel: (MakeMealViewModel),
    textSize: (TextUnit) = 20.sp
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        // 控制菜单展开
        expanded = expanded,
        // 点击文本框时，自动切换展开状态
        onExpandedChange = { expanded = it },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = newOrder?.mealType?.takeUnless { it == MealType.UNKNOWN }?.getDisplayName()
                ?: "请选择餐别",
            onValueChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(
                    type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                    enabled = true
                )
                .padding(horizontal = 16.dp, vertical = 4.dp),
            readOnly = true,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            textStyle = TextStyle(fontSize = textSize),
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
                .shadow(4.dp, shape = RoundedCornerShape(8.dp))  // 阴影+圆角
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
        ) {
            MealType.entries.toList().forEach { type ->
                if (type != MealType.UNKNOWN) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                type.getDisplayName(),
                                fontSize = textSize
                            )
                        },
                        onClick = {
                            viewModel.setMealType(type)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

fun confirmOrder (
    viewModel: (MakeMealViewModel),
    showError: (String) -> Unit
) {
    val isElderEmpty = viewModel.getSelectedElderList().isEmpty()
    val isDishEmpty = viewModel.getSelectedDishList().isEmpty() &&
            viewModel.getSelectedTempDishList().isEmpty()
    val isTypeEmpty = viewModel.newOrder.value.mealType == MealType.UNKNOWN
    if (isElderEmpty || isDishEmpty || isTypeEmpty) {
        val msg = "请选择:\n" +
                (if (isTypeEmpty) "  ->餐品类别\n" else "") +
                (if (isElderEmpty) "  ->至少一个用餐人员\n" else "") +
                (if (isDishEmpty) "  ->至少一个餐品\n" else "")
        showError(msg)
    } else {
        viewModel.confirmOrder()
    }
}
@Composable
fun UserPromptDialog(
    onDismiss: () -> Unit, // 关闭对话框的回调（取消/点击外部）
    onConfirm: (String) -> Unit // 确定修改的回调（传递新名称）
) {
    var userPrompt by remember { mutableStateOf("") }
    // 仅当visible为true时显示对话框
    AlertDialog(
        onDismissRequest = {},
        title = { Text("今天我想吃：", fontSize = 20.sp) },
        text = {
            BasicTextField(
                value = userPrompt,
                onValueChange = { userPrompt = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 18.sp
                ),
                decorationBox = { innerTextField ->
                    if (userPrompt.isEmpty()) {
                        Text(
                            text = "今天想吃点啥？（可选）",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            fontSize = 18.sp
                        )
                    }
                    innerTextField()
                }
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(userPrompt)
                }
            ) {
                Text("确定", fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
            }
        }
    )
}
