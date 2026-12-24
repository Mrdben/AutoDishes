package com.mrdben.autodishes.familygraphs.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mrdben.autodishes.MyApplication
import com.mrdben.autodishes.familygraphs.viewmodel.FamilyViewModel
import com.mrdben.autodishes.familygraphs.data.getDisplayName
import com.mrdben.autodishes.utils.DialogType
import com.mrdben.autodishes.utils.MessageDialog
import com.mrdben.autodishes.utils.utcToLocalTime

/**
 * 老人详情页面
 * @param elderId 要展示的老人数据
 * @param onBackClick 返回上一页的回调
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElderDetailScreen(
    elderId: String,
    onBackClick: () -> Unit,
    onEditElder: (String) -> Unit,
    readOnly: Boolean = false,
    onToElderList: () -> Unit,
    viewModel: FamilyViewModel = viewModel(factory = MyApplication.Factory)
) {
    val elders by viewModel.elders.collectAsStateWithLifecycle()
    val elder = elders.firstOrNull { it.elderId == elderId }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showRecordInfo by remember { mutableStateOf(false) }

    // 脚手架布局（带顶部栏）
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "家人详情") },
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
            if (elder != null) {
                if (readOnly) {
                    val isSelected = viewModel.isElderSelected(elderId)
                    val toggleSelection = {
                        viewModel.changeElderSelection(elderId, isSelected)
                        onBackClick()
                    }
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
                                text = if (isSelected) "已选入本餐" else "未选入本餐",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isSelected) {
                                OutlinedButton(onClick = toggleSelection) {
                                    Text("取消选择")
                                }
                            } else {
                                Button(onClick = toggleSelection) {
                                    Text("加入本餐")
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onEditElder(elderId) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("编辑成员", fontSize = 18.sp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                            ) {
                                Text("删除", color = MaterialTheme.colorScheme.error)
                            }
                            TextButton(
                                onClick = onToElderList,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("返回列表")
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (elder == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "成员信息暂不可用",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = CircleShape,
                        color = elderAvatarBackgroundColor(elder.elderId, elder.gender)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = elder.nickname.ifBlank { "家" },
                                fontSize = if (elder.nickname.length > 1) 20.sp else 28.sp,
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
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "头像昵称：${elder.nickname.ifBlank { "未设置" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${elder.age}岁 · ${elder.gender.getDisplayName()}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            ElderDetailSection(
                title = "健康信息",
                firstLabel = "过敏源",
                firstValue = elder.allergens.joinToString("、").ifBlank { "无" },
                secondLabel = "疾病",
                secondValue = elder.diseases.joinToString("、").ifBlank { "无" }
            )
            ElderDetailSection(
                title = "饮食偏好",
                firstLabel = "忌口",
                firstValue = elder.dietaryRestrictions.joinToString("、").ifBlank { "无" },
                secondLabel = "口味偏好",
                secondValue = elder.tastePreferences.joinToString("、").ifBlank { "无" }
            )
            TextButton(onClick = { showRecordInfo = !showRecordInfo }) {
                Text(if (showRecordInfo) "收起记录信息" else "查看记录信息")
            }
            if (showRecordInfo) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ElderDetailField("成员编号", elder.elderId)
                        ElderDetailField("用户编号", elder.userId.toString())
                        ElderDetailField("创建时间", utcToLocalTime(elder.createdAt))
                        ElderDetailField("修改时间", utcToLocalTime(elder.updatedAt))
                    }
                }
            }
        }
        }
    }
    // 弹窗
    if (showDeleteConfirm && elder != null) {
        MessageDialog(
            title = "确认删除",
            message = "确定要删除该老人信息吗？\n"
                    + "\n  姓名：${elder.name}"
                    + "\n  性别：${elder.gender.getDisplayName()}"
                    + "\n  年龄：${elder.age}",
            type = DialogType.WARNING,
            onConfirm = {
                showDeleteConfirm = false
                viewModel.removeElder(elderId)
                onBackClick()
            },
            onDismiss = { showDeleteConfirm = false },
            showDismiss = true
        )
    }
}

@Composable
private fun ElderDetailSection(
    title: String,
    firstLabel: String,
    firstValue: String,
    secondLabel: String,
    secondValue: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            ElderDetailField(firstLabel, firstValue)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ElderDetailField(secondLabel, secondValue)
        }
    }
}

@Composable
private fun ElderDetailField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
