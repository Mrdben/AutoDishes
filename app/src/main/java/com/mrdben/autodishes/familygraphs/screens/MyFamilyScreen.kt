package com.mrdben.autodishes.familygraphs.screens

import androidx.activity.compose.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog

import com.mrdben.autodishes.MyApplication
import com.mrdben.autodishes.data.SortType
import com.mrdben.autodishes.data.SortOrder
import com.mrdben.autodishes.data.WorkState
import com.mrdben.autodishes.familygraphs.viewmodel.FamilyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyFamilyScreen(
    selectable: (Boolean) = false,
    onAddElderClick: () -> Unit,
    onBackClick: () -> Unit,
    onElderClick: (String) -> Unit,
    onViewDishList: () -> Unit,
    onViewOrderList: () -> Unit,
    onMakeMealClick: () -> Unit,
    onUserProfile: () -> Unit,
    familyViewModel: FamilyViewModel = viewModel(factory = MyApplication.Factory)
) {
    // 订阅家庭数据（生命周期安全）
    val elders by familyViewModel.elders.collectAsStateWithLifecycle()
    val currentUserProfile by familyViewModel.userProfile.collectAsStateWithLifecycle()
    val currentSortState by familyViewModel.currentSortState.collectAsStateWithLifecycle()
    val searchKeyword by familyViewModel.searchKeyword.collectAsStateWithLifecycle()
    var selectedElderIds by remember { mutableStateOf(familyViewModel.getElderSelectionList()) }
    val workState by familyViewModel.workState.collectAsStateWithLifecycle()
    val pullToRefreshState = rememberPullToRefreshState()
    val visibleElderIds = elders.map { it.elderId }
    val isSearching = searchKeyword.isNotBlank()
    val isRefreshing = workState == WorkState.Loading
    BackHandler {
        // 如果当前正在搜索 → 先清空搜索，不退出页面
        if (isSearching) {
            familyViewModel.clearSearch()
        } else {
            onBackClick()
        }
    }
    Scaffold(
        // 1. 顶部栏（可选）：页面标题/菜单
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(if (selectable) "选择成员" else "${currentUserProfile.familyName} (${elders.size})")
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isSearching) {
                            familyViewModel.clearSearch()
                        } else {
                            onBackClick()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isSearching) "清除搜索" else "返回"
                        )
                    }
                },
                actions = {
                    MenuIconButton(
                        currentSortState = currentSortState,
                        onUserProfile = onUserProfile,
                        onSortByName = { familyViewModel.toggleSortType(SortType.NAME) },
                        onSortByAge = { familyViewModel.toggleSortType(SortType.AGE)},
                        onSortByGender = { familyViewModel.toggleSortType(SortType.GENDER)},
                        onSearch = { searchText -> familyViewModel.search(searchText) },
                        onAddElder = if (selectable) onAddElderClick else null
                    )
                }
            )
        },
        bottomBar = {
            if (selectable) {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "已选 ${selectedElderIds.size} 人",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Button(
                            onClick = {
                                familyViewModel.setElderSelectionList(selectedElderIds)
                                onMakeMealClick()
                            },
                            enabled = !isRefreshing
                        ) {
                            Text("确认选择")
                        }
                    }
                }
            } else {
                NavigationBar {
                    NavigationBarItem(
                        selected = true,
                        onClick = {},
                        icon = { Icon(Icons.Default.People, contentDescription = null) },
                        label = { Text("家庭") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onViewDishList,
                        icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                        label = { Text("菜谱") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onMakeMealClick,
                        icon = { Icon(Icons.Default.Restaurant, contentDescription = null) },
                        label = { Text("做饭") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onViewOrderList,
                        icon = { Icon(Icons.Default.History, contentDescription = null) },
                        label = { Text("记录") }
                    )
                }
            }
        },
        // 2. 悬浮按钮（可选）：新增老人
        floatingActionButton = {
            if (!selectable) {
                FloatingActionButton(onClick = onAddElderClick) {
                    Icon(Icons.Default.Add, contentDescription = "添加老人")
                }
            }
        },
        // 3. 悬浮按钮位置（可选，默认右下角）
        floatingActionButtonPosition = FabPosition.End,
        // 4. 页面主内容区（必选）：你的 LazyColumn 列表
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pullToRefresh(
                    isRefreshing = isRefreshing,
                    onRefresh = { familyViewModel.refreshElderList() },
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
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = (pullToRefreshState.distanceFraction * 80).dp)
            ) {
                if (isSearching) {
                    Text(
                        text = "搜索结果：$searchKeyword",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 18.sp
                    )
                }
                if (selectable && visibleElderIds.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                    ) {
                        TextButton(onClick = {
                            selectedElderIds = (selectedElderIds + visibleElderIds).distinct()
                        }) {
                            Text(if (isSearching) "全选结果" else "全选")
                        }
                        TextButton(onClick = {
                            val unselectedVisibleIds = visibleElderIds.filterNot { it in selectedElderIds }
                            selectedElderIds = (selectedElderIds - visibleElderIds.toSet()) + unselectedVisibleIds
                        }) {
                            Text(if (isSearching) "反选结果" else "反选")
                        }
                    }
                }
                // 你的主内容：标题、LazyColumn 列表等
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(
                            horizontal = if (selectable) 16.dp else 26.dp,
                            vertical = if (selectable) 8.dp else 18.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(if (selectable) 12.dp else 16.dp)
                ) {
                    if (elders.isNotEmpty()) {
                        items(elders, key = { it.elderId }) { elder ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (selectable) {
                                            familyViewModel.setElderSelectionList(selectedElderIds)
                                        }
                                        onElderClick(elder.elderId)
                                    }
                            ) {
                                ElderListItem(
                                    elder = elder,
                                    checked = selectable && elder.elderId in selectedElderIds,
                                    onCheckedChange = if (selectable) {
                                        { checked: Boolean ->
                                            selectedElderIds = if (checked) {
                                                selectedElderIds + elder.elderId
                                            } else {
                                                selectedElderIds - elder.elderId
                                            }
                                        }
                                    } else null
                                )
                            }
                        }
                    } else {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    Icons.Default.People,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = if (isSearching) "没有找到家人" else "还没有家人信息",
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = when {
                                        isSearching -> "试试其他关键词"
                                        selectable -> "打开右上角菜单添加成员"
                                        else -> "点击右下角的加号添加家人"
                                    },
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

@Composable
fun MenuIconButton(
    currentSortState: Pair<SortType, SortOrder>,
    onUserProfile: () -> Unit,
    onSortByName: () -> Unit,
    onSortByAge: () -> Unit,
    onSortByGender: () -> Unit,
    onSearch: (String) -> Unit,
    onAddElder: (() -> Unit)? = null
) {
    // 控制下拉菜单的显示/隐藏
    var menuExpanded by remember { mutableStateOf(false) }
    var showSearchDialog: Boolean by remember { mutableStateOf(false) }
    val (currentSortType, currentSortOrder) = currentSortState
    val arrow = if (currentSortOrder == SortOrder.ASC) " ↑" else " ↓"
    var bold: FontWeight
    var showText : String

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
        // 0. 退出登录
        DropdownMenuItem(
            text = { Text("用户信息",
                fontSize = 18.sp,
            )},
            onClick = {
                onUserProfile()
                menuExpanded = false // 点击后关闭菜单
            }
        )
        if (onAddElder != null) {
            DropdownMenuItem(
                text = { Text("添加成员", fontSize = 18.sp) },
                onClick = {
                    menuExpanded = false
                    onAddElder()
                }
            )
        }
        HorizontalDivider()
        // 2. 按姓名排序
        if (currentSortType == SortType.NAME) {
            bold = FontWeight.Bold
            showText = arrow
        } else {
            bold = FontWeight.Medium
            showText = ""
        }
        DropdownMenuItem(
            text = {  Text( "按姓名排序 $showText",
                fontSize = 18.sp,
                fontWeight = bold
            )},
            onClick = {
                onSortByName()
                menuExpanded = false
            }
        )
        // 3. 按年龄排序
        if (currentSortType == SortType.AGE) {
            bold = FontWeight.Bold
            showText = arrow
        } else {
            bold = FontWeight.Medium
            showText = ""
        }
        DropdownMenuItem(
            text = { Text("按年龄排序 $showText",
                fontSize = 18.sp,
                fontWeight = bold
            )},
            onClick = {
                onSortByAge()
                menuExpanded = false
            }
        )
        // 4. 按性别排序
        if (currentSortType == SortType.GENDER) {
            bold = FontWeight.Bold
            showText = arrow
        } else {
            bold = FontWeight.Medium
            showText = ""
        }
        DropdownMenuItem(
            text = { Text("按性别排序 $showText",
                fontSize = 18.sp,
                fontWeight = bold
            )},
            onClick = {
                onSortByGender()
                menuExpanded = false
            }
        )
        HorizontalDivider()
        // 5. 搜索
        DropdownMenuItem(
            text = { Text("搜索家庭成员",
                fontSize = 18.sp)},
            onClick = {
                menuExpanded = false
                showSearchDialog = true // 打开搜索弹窗
            }
        )
    }

    SearchElderDialog (
        showDialog = showSearchDialog,
        onDismiss = {showSearchDialog = false},
        onSearch = {searchText->
            showSearchDialog = false
            onSearch(searchText)
        }
    )
}

@Composable
fun SearchElderDialog (
    showDialog: Boolean,          // 控制显示/隐藏
    onDismiss: () -> Unit,        // 取消
    onSearch: (String) -> Unit    // 确定搜索
) {
    if (!showDialog) return

    var searchText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "搜索家庭成员",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 12.dp),
                    fontSize = 18.sp
                )

                // 搜索输入框
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("请输入成员姓名") },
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
