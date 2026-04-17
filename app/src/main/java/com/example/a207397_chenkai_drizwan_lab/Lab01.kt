package com.example.a207397_chenkai_drizwan_lab



import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Lab01(onBackClick: () -> Unit) {
    // 基础版特征 1：使用普通的  状态管理涵盖金额输入、下拉菜单的货币与银行选择等
    var sendAmount by remember { mutableStateOf("1000") }
    var showSuccessMessage by remember { mutableStateOf(false) }
    val fee = 4.50

    val currencies = listOf("USD", "EUR", "CNY")
    val banks = listOf("HSBC", "BOA", "BOC")

    var selectedCurrency by remember { mutableStateOf(currencies[0]) }
    var selectedBank by remember { mutableStateOf(banks[0]) }

    var currencyMenuExpanded by remember { mutableStateOf(false) }
    var bankMenuExpanded by remember { mutableStateOf(false) }

    //  基础版特征 2：原始计算逻辑，无 dSOf 性能优化并通过基本的线性逻辑实时计算扣除固定手续费后的目标金额，未采用持久化或性能优化手段
    val (exchangeRate, targetCurrency) = when (selectedCurrency) {
        "USD" -> Pair(0.92, "EUR")
        "EUR" -> Pair(7.80, "CNY")
        "CNY" -> Pair(0.14, "USD")
        else -> Pair(1.0, "USD")
    }

    val amountDouble = sendAmount.toDoubleOrNull() ?: 0.0
    val receiveAmount = if (amountDouble > fee) (amountDouble - fee) * exchangeRate else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lab 01") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        //  箭头
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回大厅")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {

            OutlinedTextField(
                value = sendAmount,
                onValueChange = {
                    sendAmount = it
                    showSuccessMessage = false // 手动隐藏提示文本
                    //  布局采用了标准的 Sc 配合输入框与下拉菜单组件
                },
                label = { Text("YOU SENT ($selectedCurrency)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
// 货币选择逻辑，并增加了一个重置 更新状态，使文本字段显示新的货币 关闭下拉菜单
            ExposedDropdownMenuBox(
                expanded = currencyMenuExpanded,
                onExpandedChange = { currencyMenuExpanded = !currencyMenuExpanded }
            ) {
                OutlinedTextField(
                    value = selectedCurrency,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Currency") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = currencyMenuExpanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = currencyMenuExpanded, onDismissRequest = { currencyMenuExpanded = false }) {
                    currencies.forEach { currency ->
                        DropdownMenuItem(
                            text = { Text(currency) },
                            onClick = {
                                selectedCurrency = currency
                                currencyMenuExpanded = false
                                showSuccessMessage = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = bankMenuExpanded,
                onExpandedChange = { bankMenuExpanded = !bankMenuExpanded }
            ) {
                OutlinedTextField(
                    value = selectedBank,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Bank") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bankMenuExpanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = bankMenuExpanded, onDismissRequest = { bankMenuExpanded = false }) {
                    banks.forEach { bank ->
                        DropdownMenuItem(
                            text = { Text(bank) },
                            onClick = {
                                selectedBank = bank
                                bankMenuExpanded = false
                                showSuccessMessage = false
                            }
                        )
                    }
                }
            }
// 此模块负责结果显示和最终确认操作        显示以所选货币扣除的交易手续费     显示用于转换的实时汇率  将数字格式化
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "FEE: -$fee $selectedCurrency")
            Text(text = "ON TIME RATE: x $exchangeRate")
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "HE GOT ($targetCurrency): ${String.format(Locale.US, "%.2f", receiveAmount)}",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(onClick = { showSuccessMessage = true }, modifier = Modifier.fillMaxWidth()) {
                Text("GO ON")
            }

            // 基础版特征 3：在底部显示纯文本，
            if (showSuccessMessage) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Successfully sent to $selectedBank!",
                    color = Color(0xFF00C853), // 纯正的成功绿
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}