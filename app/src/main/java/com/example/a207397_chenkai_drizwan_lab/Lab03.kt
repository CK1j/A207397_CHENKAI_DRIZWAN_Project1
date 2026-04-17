package com.example.a207397_chenkai_drizwan_lab

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Lab03(onBackClick: () -> Unit) {
    // 1. 状态管理 使用  可以在屏幕旋转或后台回收后依然保留用户输入的数据
    var sendAmount by rememberSaveable { mutableStateOf("1000") }
    var selectedCurrency by rememberSaveable { mutableStateOf("USD") }
    var selectedBank by rememberSaveable { mutableStateOf("HSBC") }
    var selectedPaymentMethod by rememberSaveable { mutableStateOf("Online Banking") }
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var detailsExpanded by rememberSaveable { mutableStateOf(false) }
    // 静态配置数据：定义余额、手续费及下拉菜单的可选项
    val balance = 9000.00
    val fee = 4.50
    val currencies = listOf("USD", "EUR", "CNY")
    val banks = listOf("HSBC", "BOA", "BOC")
    val paymentMethods = listOf("Online Banking", "Bank Transfer", "Debit Card")
//  交互状态：控制三个下拉菜单是否展开的布尔值
    var currencyMenuExpanded by remember { mutableStateOf(false) }
    var bankMenuExpanded by remember { mutableStateOf(false) }
    var paymentMenuExpanded by remember { mutableStateOf(false) }

    // 计算逻辑
    val amountDouble = sendAmount.toDoubleOrNull() ?: 0.0
    val amountToConvert = if (amountDouble > fee) amountDouble - fee else 0.0

    val exchangeInfo by remember {
        derivedStateOf {
            when (selectedCurrency) {
                "USD" -> Pair(0.92, "EUR")
                "EUR" -> Pair(7.80, "CNY")
                "CNY" -> Pair(0.14, "USD")
                else -> Pair(1.0, "USD")
            }
        }
    }
    val exchangeRate = exchangeInfo.first
    val targetCurrency = exchangeInfo.second
    val receiveAmount = amountToConvert * exchangeRate
//定义主题颜色，保持  风格统一
    val wiseTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = WiseDark,
        unfocusedBorderColor = Color.LightGray,
        focusedLabelColor = WiseDark,
        cursorColor = WiseDark
    )

    Scaffold(
        containerColor = WiseBackground,
        topBar = {
            TopAppBar(
                title = { Text("Wize Finance", fontWeight = FontWeight.ExtraBold, color = WiseDark, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = WiseDark)
                    }
                },
                actions = {
                    TextButton(onClick = {
                        sendAmount = "1000"
                        selectedCurrency = "USD"
                        selectedBank = "HSBC"
                        selectedPaymentMethod = "Online Banking"
                    }) {
                        Text("Transfer", color = WiseGreen, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = {
                        sendAmount = ""
                        selectedBank = ""
                        selectedPaymentMethod = ""
                    }) {
                        Text("Top up", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WiseBackground)
            )
        },
        bottomBar = {
            Surface(modifier = Modifier.fillMaxWidth(), color = WiseBackground, shadowElevation = 8.dp) {
                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier.padding(16.dp).fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WiseGreen, contentColor = WiseDark),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Text("Continue", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            //  修改 1：在最上方显示余额
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(text = "Available Balance", color = Color.Gray, fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = String.format(Locale.US, "%,.2f", balance),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = WiseDark
                        )
                        Spacer(modifier = Modifier.width(9.dp))
                        Text(text = "USD", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = WiseGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            //  交易设置卡片 交易设置卡片 (主操作区)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(width = 4.dp, height = 18.dp).background(WiseGreen))
                        Spacer(Modifier.width(8.dp))
                        Text("TRANSACTION SETTINGS", fontWeight = FontWeight.Bold, color = WiseGreen, letterSpacing = 1.sp, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = sendAmount,
                        onValueChange = { sendAmount = it },
                        label = { Text("Amount to send") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = wiseTextFieldColors,
                        prefix = { Text("$ ", color = WiseGreen, fontWeight = FontWeight.Bold) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 币种选择 币种选择下拉菜单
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
                            colors = wiseTextFieldColors,
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(expanded = currencyMenuExpanded, onDismissRequest = { currencyMenuExpanded = false }, containerColor = Color.White) {
                            currencies.forEach { curr ->
                                DropdownMenuItem(text = { Text(curr, color = WiseDark) }, onClick = { selectedCurrency = curr; currencyMenuExpanded = false })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 银行选择 使用动画 实现平滑的展开折叠动画
                    ExposedDropdownMenuBox(
                        expanded = bankMenuExpanded,
                        onExpandedChange = { bankMenuExpanded = !bankMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedBank,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Recipient Bank") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bankMenuExpanded) },
                            colors = wiseTextFieldColors,
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(expanded = bankMenuExpanded, onDismissRequest = { bankMenuExpanded = false }, containerColor = Color.White) {
                            banks.forEach { b ->
                                DropdownMenuItem(text = { Text(b, color = WiseDark) }, onClick = { selectedBank = b; bankMenuExpanded = false })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 付款方式选择
                    ExposedDropdownMenuBox(
                        expanded = paymentMenuExpanded,
                        onExpandedChange = { paymentMenuExpanded = !paymentMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedPaymentMethod,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Payment Method") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = paymentMenuExpanded) },
                            colors = wiseTextFieldColors,
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(expanded = paymentMenuExpanded, onDismissRequest = { paymentMenuExpanded = false }, containerColor = Color.White) {
                            paymentMethods.forEach { method ->
                                DropdownMenuItem(text = { Text(method, color = WiseDark) }, onClick = { selectedPaymentMethod = method; paymentMenuExpanded = false })
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 修改 2：更详细的账单结果卡片
            Card(
                colors = CardDefaults.cardColors(containerColor = WiseDark),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { detailsExpanded = !detailsExpanded }
                    .animateContentSize(animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium))
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(text = "Recipient gets", color = Color.Green.copy(alpha = 0.6f), fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = String.format(Locale.US, "%,.2f", receiveAmount),
                            color = WiseGreen,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = targetCurrency, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                    }

                    if (detailsExpanded) {
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(16.dp))

                        // 详细账单明细
                        DetailRow("You send", "$sendAmount $selectedCurrency")
                        DetailRow("Our fee (fixed)", "-$fee $selectedCurrency", labelColor = Color.Blue.copy(alpha = 0.7f))
                        DetailRow("Total to convert", String.format(Locale.US, "%.2f %s", amountToConvert, selectedCurrency))

                        Spacer(modifier = Modifier.height(8.dp))

                        DetailRow("Guaranteed Rate", "1 $selectedCurrency = $exchangeRate $targetCurrency", valueColor = WiseGreen)
                        DetailRow("Payment via", selectedPaymentMethod)
                        DetailRow("Est. Arrival", "In seconds", valueColor = Color(0xFF4CAF50))

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(8.dp))

                        // 引用号（让它看起来更真实）
                        Text(
                            text = "Ref: WIZE-${System.currentTimeMillis().toString().takeLast(6)}",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 10.sp
                        )
                    } else {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Tap to view full breakdown ▾", color = WiseGreen.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                containerColor = Color.Green,
                title = { Text("Transfer Confirmed", color = WiseDark, fontWeight = FontWeight.Bold) },
                text = { Text("Successfully sent funds to $selectedBank. Your updated balance is $${String.format("%.2f", balance - amountDouble)}.") },
                confirmButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Finish", color = WiseDark, fontWeight = FontWeight.ExtraBold)
                    }
                }
            )
        }
    }
}
// 辅助组件：用于在详情列表中显示每一行数据
@Composable
fun DetailRow(
    label: String,
    value: String,
    valueColor: Color = Color.White,
    labelColor: Color = Color.White.copy(alpha = 0.7f)
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = labelColor, fontSize = 14.sp)
        Text(text = value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}