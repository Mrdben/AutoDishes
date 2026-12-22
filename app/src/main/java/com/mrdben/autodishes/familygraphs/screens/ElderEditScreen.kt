package com.mrdben.autodishes.familygraphs.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mrdben.autodishes.MyApplication
import com.mrdben.autodishes.familygraphs.data.DEFAULT_ELDER
import com.mrdben.autodishes.familygraphs.data.Elder
import com.mrdben.autodishes.familygraphs.data.Gender
import com.mrdben.autodishes.familygraphs.viewmodel.FamilyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElderEditScreen(
    elderId: String,
    onCancel: () -> Unit,
    viewModel: FamilyViewModel = viewModel(factory = MyApplication.Factory)
) {
    var elder by remember {mutableStateOf<Elder?>(null)}
    val focusManager = LocalFocusManager.current
    LaunchedEffect(elderId) {
        elder = if (elderId.isBlank()) {
            DEFAULT_ELDER
        } else {
            viewModel.getElderById(elderId) ?: DEFAULT_ELDER
        }
    }

    // 3. 等待数据加载完成（必须）
    val currentElder = elder ?: return // 空的时候不渲染界面

    // ======================= 基础信息 =======================
    var name by remember { mutableStateOf(currentElder.name) }
    var nickname by remember(currentElder.elderId) { mutableStateOf(currentElder.nickname) }
    var age by remember { mutableStateOf(currentElder.age.toString()) }
    var gender by remember { mutableStateOf(currentElder.gender) }

    // ======================= 选项组（预设多选） =======================
    // 过敏源
    val allergenOptions = listOf("海鲜", "牛奶","羊肉", "鸡蛋", "花生/坚果", "芒果","菠萝","榴莲")
    var selectedAllergens by remember { mutableStateOf(currentElder.allergens.intersect(allergenOptions).toList()) }
    var otherAllergens by remember { mutableStateOf(currentElder.allergens - allergenOptions)}

    // 疾病
    val diseaseOptions = listOf("高血压", "糖尿病", "心脏病", "高血脂", "关节炎", "骨质疏松","痛风","脂肪肝")
    var selectedDiseases by remember { mutableStateOf(currentElder.diseases.intersect(diseaseOptions).toList()) }
    var otherDiseases by remember { mutableStateOf(currentElder.diseases - diseaseOptions)}
    // 忌口
    val dietOptions = listOf("辛辣", "生冷","下水/内脏","香菜", "油腻", "过甜", "过咸", "硬质食物")
    var selectedDiet by remember { mutableStateOf(currentElder.dietaryRestrictions.intersect(dietOptions).toList()) }
    var otherDiet by remember { mutableStateOf(currentElder.dietaryRestrictions - dietOptions)}
    // 口味偏好
    val tasteOptions = listOf("清淡", "偏甜", "偏咸", "偏酸", "软烂", "流质","素食","高蛋白/高营养")
    var selectedTaste by remember { mutableStateOf(currentElder.tastePreferences.intersect(tasteOptions).toList()) }
    var otherTaste by remember { mutableStateOf(currentElder.tastePreferences - tasteOptions)}
    // ======================= 页面结构 =======================
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (elderId.isBlank()) "新增家庭成员" else "编辑成员信息") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回")
                    }
                }
            )
        },
        bottomBar = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        val newElder = currentElder.copy(
                            name = name,
                            nickname = nickname.trim(),
                            age = age.toIntOrNull() ?: 0,
                            gender = gender,
                            allergens = selectedAllergens + otherAllergens,
                            diseases = selectedDiseases + otherDiseases,
                            dietaryRestrictions = selectedDiet + otherDiet,
                            tastePreferences = selectedTaste + otherTaste
                        )
                        if (elderId.isBlank()) {
                            viewModel.addElder(newElder)
                        } else {
                            viewModel.updateElder(newElder)
                        }
                        onCancel()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("确认保存", fontSize = 18.sp)
                }
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("取消", fontSize = 18.sp)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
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
                        color = elderAvatarBackgroundColor(currentElder.elderId, gender)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = nickname.ifBlank { "家" },
                                fontSize = if (nickname.length > 1) 20.sp else 28.sp,
                                color = Color.White
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("头像预览", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (nickname.isBlank()) "留空后保存时自动生成" else "昵称：$nickname",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
            Text("基础信息", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("姓名", fontSize = 18.sp)},
                textStyle = TextStyle(fontSize = 20.sp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = nickname,
                onValueChange = { if (it.length <= 2) nickname = it },
                label = { Text("头像昵称（最多2字）", fontSize = 18.sp) },
                supportingText = { Text("可留空") },
                textStyle = TextStyle(fontSize = 20.sp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = age,
                onValueChange = { newAge ->
                    // 只允许输入数字
                    if (newAge.all { char -> char.isDigit() }) {
                        age = newAge
                    }
                },
                label = { Text("年龄", fontSize = 18.sp) },
                textStyle = TextStyle(fontSize = 20.sp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("性别：  ", fontSize = 18.sp, modifier = Modifier.padding(vertical = 4.dp))
                RadioButton(
                    selected = gender == Gender.MALE,
                    onClick = { gender = Gender.MALE }
                )
                Text("男", fontSize = 18.sp)
                RadioButton(
                    selected = gender == Gender.FEMALE,
                    onClick = { gender = Gender.FEMALE }
                )
                Text("女", fontSize = 18.sp)
            }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("健康信息", style = MaterialTheme.typography.titleLarge)
                    Text("过敏源", style = MaterialTheme.typography.titleMedium)
                    MultiOptionBoxes(
                        options = allergenOptions,
                        selected = selectedAllergens,
                        onSelect = { selectedAllergens = it }
                    )
                    OtherBox(
                        options = otherAllergens,
                        onSelect = { otherAllergens = it }
                    )
                    HorizontalDivider()
                    Text("疾病", style = MaterialTheme.typography.titleMedium)
                    MultiOptionBoxes(
                        options = diseaseOptions,
                        selected = selectedDiseases,
                        onSelect = { selectedDiseases = it }
                    )
                    OtherBox(
                        options = otherDiseases,
                        onSelect = { otherDiseases = it }
                    )
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("饮食偏好", style = MaterialTheme.typography.titleLarge)
                    Text("饮食忌口", style = MaterialTheme.typography.titleMedium)
                    MultiOptionBoxes(
                        options = dietOptions,
                        selected = selectedDiet,
                        onSelect = { selectedDiet = it }
                    )
                    OtherBox(
                        options = otherDiet,
                        onSelect = { otherDiet = it }
                    )
                    HorizontalDivider()
                    Text("口味偏好", style = MaterialTheme.typography.titleMedium)
                    MultiOptionBoxes(
                        options = tasteOptions,
                        selected = selectedTaste,
                        onSelect = { selectedTaste = it }
                    )
                    OtherBox(
                        options = otherTaste,
                        onSelect = { otherTaste = it }
                    )
                }
            }
            // 8. 老人ID（可选展示，便于调试/管理）
            Text(
                text = "成员编号：${currentElder.elderId}",
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = TextAlign.Right
            )
        }
    }
}

// ======================= 多选标签组件（复用） =======================
@Composable
fun MultiOptionBoxes(
    options: List<String>,
    selected: List<String>,
    onSelect: (List<String>) -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option in selected
            FilterChip(
                selected = isSelected,
                onClick = {
                    onSelect(if (isSelected) selected - option else selected + option)
                },
                label = { Text(option) }
            )
        }
    }
}
@Composable
fun ColumnBoxes(
    options: List<String>,
    selected: List<String>,
    onSelect: (List<String>) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { option ->
            val isSelected = selected.contains(option)
            CheckboxRow(
                option,
                checked = isSelected,
                onCheckedChange ={
                    val newList = if (isSelected) selected - option else selected + option
                    onSelect(newList)
                }
            )
        }
    }
}
@Composable
fun CheckboxRow(
    text: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { onCheckedChange?.invoke(!checked) }
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Text(
            text = text,
            fontSize = 18.sp,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}
@Composable
fun OtherBox(
    options: List<String>,
    onSelect: (List<String>) -> Unit,
) {
    // 内部维护输入框的原始文本（允许随便输入符号）
    val inputText = remember { mutableStateOf(options.joinToString(", ")) }
    val isSelected = options.isNotEmpty()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(end = 20.dp).padding(bottom = 10.dp)
    ) {
        Checkbox(
            checked = isSelected,
            onCheckedChange = {
                if (isSelected) {
                    onSelect(emptyList())
                    inputText.value = ""
                } else {
                    inputText.value = "" // 清空输入框
                    onSelect(listOf(""))
                }
            }
        )

        TextField(
            value = inputText.value,
            onValueChange = { newText ->
                inputText.value = newText
            },
            label = { Text("其他（用逗号分隔）") },
            modifier = Modifier
                .fillMaxWidth()
                // 失去焦点时 才执行切割格式化
                .onFocusChanged { focusState ->
                    if (!focusState.isFocused) { // 失去焦点
                        val finalList = otherSplit(inputText.value)
                        // 更新列表
                        onSelect(finalList)
                        // 同时把输入框格式化成干净的文字
                        inputText.value = finalList.joinToString(", ")
                    }
                },
            enabled = isSelected,
            singleLine = true,
            textStyle = TextStyle(fontSize = 18.sp),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

fun otherSplit(
    longString : String
): List<String> {
    return longString.split("[ ,，、;]".toRegex()) // 按各种分隔符切
        .filter { it.isNotBlank() }  // 去空
}
