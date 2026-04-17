    package com.example.a207397_chenkai_drizwan_lab



    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.text.KeyboardOptions
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.automirrored.filled.ArrowBack
    import androidx.compose.material3.*
    import androidx.compose.runtime.*
    import androidx.compose.runtime.saveable.rememberSaveable
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.text.input.KeyboardType
    import androidx.compose.ui.unit.dp
    import java.util.Locale

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun Lab02(onBackClick: () -> Unit) {

        var sendAmount by rememberSaveable { mutableStateOf("1000") }
        var selectedCurrency by rememberSaveable { mutableStateOf("USD") }
        var selectedBank by rememberSaveable { mutableStateOf("HSBC") }
        var showDialog by rememberSaveable { mutableStateOf(false) }

        val fee = 4.50
        val currencies = listOf("USD", "EUR", "CNY")
        val banks = listOf("HSBC", "BOA", "BOC")

        var currencyMenuExpanded by remember { mutableStateOf(false) }
        var bankMenuExpanded by remember { mutableStateOf(false) }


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

        val receiveAmount by remember {
            derivedStateOf {
                val amountDouble = sendAmount.toDoubleOrNull() ?: 0.0
                if (amountDouble > fee) (amountDouble - fee) * exchangeRate else 0.0
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Lab 02:") },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {

                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Main")
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {

                OutlinedTextField(
                    value = sendAmount,
                    onValueChange = { sendAmount = it },
                    label = { Text("YOU SENT ($selectedCurrency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                ExposedDropdownMenuBox(
                    expanded = currencyMenuExpanded,
                    onExpandedChange = { currencyMenuExpanded = !currencyMenuExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCurrency,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("SELECT CURRENCY") },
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
                        label = { Text("SELECT BANK") },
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
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "FEE: -$fee $selectedCurrency")
                Text(text = "ON TIME RATE: x $exchangeRate")
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "HE GOT ($targetCurrency): ${String.format(Locale.US, "%.2f", receiveAmount)}",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(32.dp))

                Button(onClick = { showDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("GO ON")
                }
            }


            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = { Text("Transaction Status") },
                    text = { Text("Successfully sent to $selectedBank!") },
                    confirmButton = {
                        TextButton(onClick = { showDialog = false }) {
                            Text("OK")
                        }
                    }
                )
            }
        }
    }