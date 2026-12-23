package com.mrdben.autodishes.ordergraphs.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.mrdben.autodishes.MyApplication
import com.mrdben.autodishes.data.SortOrder
import com.mrdben.autodishes.data.WorkState
import com.mrdben.autodishes.ordergraphs.data.MealType
import com.mrdben.autodishes.ordergraphs.data.Order
import com.mrdben.autodishes.ordergraphs.data.getDisplayName
import com.mrdben.autodishes.ordergraphs.viewmodel.OrderViewModel
import com.mrdben.autodishes.utils.utcToLocalTime


// ==========================
// 主页面：菜品列表页面
// ==========================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderListScreen(
    viewModel: OrderViewModel = viewModel(factory = MyApplication.Factory),
    onOrderClick: (String) -> Unit,
    onBackClick: () -> Unit,
    onMakeMealClick: () -> Unit,
    onViewElderList: () -> Unit,
    onViewDishList: () -> Unit,
    onUserProfile: () -> Unit
) {
    // 观察数据变化
    val orderList by viewModel.currentOrderList.collectAsStateWithLifecycle()
    val currentFilterType by viewModel.currentFilterType.collectAsStateWithLifecycle()
    val currentSortType by viewModel.currentSortType.collectAsStateWithLifecycle()
    val searchKeyword by viewModel.searchKeyword.collectAsStateWithLifecycle()
    val workState by viewModel.workState.collectAsStateWithLifecycle()
    val pullToRefreshState = rememberPullToRefreshState()
    val isRefreshing = workState == WorkState.Loading

    BackHandler {
        // 如果当前正在搜索 → 先清空搜索，不退出页面
        if (searchKeyword.isNotBlank() || currentFilterType != MealType.UNKNOWN) {
            viewModel.clearFilterAndSearch()
        } else {
            onBackClick()
        }
    }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text( "我的用餐历史 (${orderList.size})") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (searchKeyword.isNotBlank() || currentFilterType != MealType.UNKNOWN) {
                            viewModel.clearFilterAndSearch()
                        } else {
                            onBackClick()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "back to last page"
                        )
                    }
                },
                actions = {
                    MenuIconButton(
                        currentFilterType = currentFilterType,
                        currentSortType = currentSortType,
                        onUserProfile = onUserProfile,
                        onChangeSort = {sortType ->
                            viewModel.setSortType(sortType) },
                        onFilterByMeal = {mealType ->
                            viewModel.setFilter(mealType) },
                        onSearch = {searchText-> viewModel.search(searchText)}
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = onViewElderList,
                    icon = { Icon(Icons.Default.People, contentDescription = null) },
                    label = { Text("家庭") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onViewDishList,
                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                    label = { Text("菜谱") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onMakeMealClick,
                    icon = { Icon(Icons.Default.Restaurant, contentDescription = null) },
                    label = { Text("做饭") }
                )
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("记录") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pullToRefresh(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.refreshOrderList() },
                    state = pullToRefreshState,
                    threshold = 120.dp
                )
        ) {
            PullToRefreshDefaults.Indicator(
                state = pullToRefreshState,
                isRefreshing = isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter)
            )
            Column(
                modifier = Modifier.fillMaxSize()
                    .padding(top = (pullToRefreshState.distanceFraction * 80).dp )

            ) {
                if (searchKeyword.isNotBlank()) {
                    Text(
                        text = "搜索结果：$searchKeyword",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 18.sp
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .padding(horizontal = 26.dp, vertical = 18.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // 列表渲染
                    if (orderList.isNotEmpty()) {
                        items(orderList, key = { it.orderId }) { order ->
                            OrderItem(
                                order = order,
                                onClick = { onOrderClick(order.orderId) },
                                viewModel = viewModel
                            )
                        }
                    } else {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    Icons.Default.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = if (searchKeyword.isNotBlank() || currentFilterType != MealType.UNKNOWN) "没有找到用餐记录" else "还没有用餐记录",
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (searchKeyword.isNotBlank() || currentFilterType != MealType.UNKNOWN) "试试其他搜索或筛选条件" else "点击下方的做饭入口，开始记录用餐",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================
// 独立的 Item 组件：单个菜品显示
// 完全解耦、可复用
// ==========================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrderItem(
    order: Order,
    onClick: () -> Unit,
    viewModel: OrderViewModel
) {
    val localMealTime = utcToLocalTime(order.mealTime)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MealAvatar(mealType = order.mealType, orderId = order.orderId, size = 48.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = localMealTime.substringBeforeLast(':').ifBlank { "时间未记录" },
                        modifier = Modifier.align(Alignment.CenterVertically),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Surface(
                        modifier = Modifier.align(Alignment.CenterVertically),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(
                            text = order.mealType.getDisplayName(),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                Text(
                    text = "用餐人（${order.elderIds.size}人）· ${viewModel.getElderNameList(order.elderIds).joinToString("、")}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "菜品（${order.dishIds.size}道）· ${viewModel.getDishNameList(order.dishIds).joinToString("、")}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun MenuIconButton(
    currentFilterType: MealType,
    currentSortType: SortOrder,
    onUserProfile: () -> Unit,
    onChangeSort:(SortOrder) -> Unit,
    onFilterByMeal: (MealType) -> Unit,
    onSearch: (String) -> Unit
) {
    // 控制下拉菜单的显示/隐藏
    var menuExpanded by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var bold: FontWeight
    var showText: String

    // 左侧菜单图标按钮
    IconButton(
        onClick = { menuExpanded = !menuExpanded },
    ) {
        Icon(
            imageVector = Icons.Default.Menu, // 三横菜单图标（Material内置）
            contentDescription = "功能菜单",
            modifier = Modifier.size(32.dp),
            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f) // 柔和化图标颜色
        )
    }
    // 下拉菜单（点击图标后显示）
    DropdownMenu(
        expanded = menuExpanded,
        onDismissRequest = { menuExpanded = false } // 点击外部关闭菜单
    ) {
        // 0. 用户信息
        DropdownMenuItem(
            text = { Text("用户信息",
                fontSize = 18.sp,
            )},
            onClick = {
                onUserProfile()
                menuExpanded = false // 点击后关闭菜单
            }
        )


        if (currentSortType == SortOrder.ASC) {
            bold = FontWeight.Bold
            showText = "√"
        } else {
            bold = FontWeight.Medium
            showText = ""
        }
        HorizontalDivider()
        DropdownMenuItem(
            text = {  Text( "时间升序 $showText",
                fontSize = 18.sp,
                fontWeight = bold
            )},
            onClick = {
                onChangeSort(SortOrder.ASC)
                menuExpanded = false
            }
        )
        if (currentSortType == SortOrder.DESC) {
            bold = FontWeight.Bold
            showText = "√"
        } else {
            bold = FontWeight.Medium
            showText = ""
        }
        DropdownMenuItem(
            text = {  Text( "时间降序 $showText",
                fontSize = 18.sp,
                fontWeight = bold
            )},
            onClick = {
                onChangeSort(SortOrder.DESC)
                menuExpanded = false
            }
        )
        HorizontalDivider()
        if (currentFilterType == MealType.BREAKFAST) {
            bold = FontWeight.Bold
            showText = "√"
        } else {
            bold = FontWeight.Medium
            showText = ""
        }
        DropdownMenuItem(
            text = {  Text( "只看早餐 $showText",
                fontSize = 18.sp,
                fontWeight = bold
            )},
            onClick = {
                onFilterByMeal(MealType.BREAKFAST)
                menuExpanded = false
            }
        )
        // 3. 只看午餐
        if (currentFilterType == MealType.LUNCH) {
            bold = FontWeight.Bold
            showText = "√"
        } else {
            bold = FontWeight.Medium
            showText = ""
        }
        DropdownMenuItem(
            text = {  Text( "只看午餐 $showText",
                fontSize = 18.sp,
                fontWeight = bold
            )},
            onClick = {
                onFilterByMeal(MealType.LUNCH)
                menuExpanded = false
            }
        )
        // 4. 只看晚餐
        if (currentFilterType == MealType.DINNER) {
            bold = FontWeight.Bold
            showText = "√"
        } else {
            bold = FontWeight.Medium
            showText = ""
        }
        DropdownMenuItem(
            text = {  Text( "只看晚餐 $showText",
                fontSize = 18.sp,
                fontWeight = bold
            )},
            onClick = {
                onFilterByMeal(MealType.DINNER)
                menuExpanded = false
            }
        )
        // 4. 只看零食
        if (currentFilterType == MealType.SNACK) {
            bold = FontWeight.Bold
            showText = "√"
        } else {
            bold = FontWeight.Medium
            showText = ""
        }
        DropdownMenuItem(
            text = {  Text( "只看零食 $showText",
                fontSize = 18.sp,
                fontWeight = bold
            )},
            onClick = {
                onFilterByMeal(MealType.SNACK)
                menuExpanded = false
            }
        )
        // 4. 看全部
        if (currentFilterType == MealType.UNKNOWN) {
            bold = FontWeight.Bold
            showText = "√"
        } else {
            bold = FontWeight.Medium
            showText = ""
        }
        DropdownMenuItem(
            text = {  Text( "看全部历史 $showText",
                fontSize = 18.sp,
                fontWeight = bold
            )},
            onClick = {
                onFilterByMeal(MealType.UNKNOWN)
                menuExpanded = false
            }
        )
        HorizontalDivider()
        // 5. 搜索
        DropdownMenuItem(
            text = { Text("搜索用餐历史",
                fontSize = 18.sp)},
            onClick = {
                menuExpanded = false
                showSearchDialog = true // 打开搜索弹窗
            }
        )
    }

    SearchDishDialog (
        showDialog = showSearchDialog,
        onDismiss = {showSearchDialog = false},
        onSearch = {searchText->
            showSearchDialog = false
            onSearch(searchText)
        }
    )
}

@Composable
fun SearchDishDialog (
    showDialog: Boolean,          // 控制显示/隐藏
    onDismiss: () -> Unit,        // 取消
    onSearch: (String) -> Unit    // 确定搜索
) {
    if (!showDialog) return

    var searchText by remember { mutableStateOf("奶奶") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "搜索用餐历史",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 12.dp),
                    fontSize = 18.sp
                )

                // 搜索输入框
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("搜索人名和菜品名") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 18.sp)
                )

                // 取消 + 确定按钮
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    // 取消
                    TextButton(onClick = onDismiss) {
                        Text("取消",fontSize = 18.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // 确定
                    TextButton(onClick = {
                        // 执行搜索
                        onSearch(searchText)
                        searchText = ""
                    }) {
                        Text("确定", fontSize = 18.sp)
                    }
                }
            }
        }
    }
}
