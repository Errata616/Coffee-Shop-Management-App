package com.example.coffeeshopmanagementsystem.feature.auth_order.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coffeeshopmanagementsystem.R
import com.example.coffeeshopmanagementsystem.core.model.User
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel? = null,
    onLoginUserSuccess: (User) -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var showRegisterDialog by remember { mutableStateOf(false) }

    val uiState by viewModel?.uiState?.collectAsState() ?: remember {
        mutableStateOf(LoginUiState())
    }

    LaunchedEffect(uiState) {
        isLoading = uiState.isLoading
        errorMessage = uiState.errorMessage
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CafePOS - Đăng nhập") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.baseline_coffee),
                    contentDescription = "Coffee image",
                    modifier = Modifier.size(120.dp),
                    contentScale = ContentScale.Fit
                )

                Text(
                    text = "Chào mừng quay trở lại!",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                errorMessage = null
                                viewModel?.clearError()
                            },
                            label = { Text("Email nhân viên") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                errorMessage = null
                                viewModel?.clearError()
                            },
                            label = { Text("Mật khẩu") },
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true
                        )

                        if (errorMessage != null) {
                            Text(
                                text = errorMessage!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Button(
                            onClick = {
                                if (viewModel != null) {
                                    viewModel.login(email, password) { user ->
                                        onLoginUserSuccess(user)
                                    }
                                } else {
                                    errorMessage = "Đăng nhập không khả dụng trong chế độ xem trước."
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isLoading
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Đăng nhập")
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel?.clearError()
                                errorMessage = null
                                showRegisterDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isLoading
                        ) {
                            Text("Đăng ký tài khoản mới")
                        }
                    }
                }
            }
        }

        if (showRegisterDialog) {
            var regFullName by remember { mutableStateOf("") }
            var regEmail by remember { mutableStateOf("") }
            var regPhone by remember { mutableStateOf("") }
            var regPassword by remember { mutableStateOf("") }
            var regRole by remember { mutableStateOf("STAFF") }
            var dialogError by remember { mutableStateOf<String?>(null) }

            AlertDialog(
                onDismissRequest = { if (!isLoading) showRegisterDialog = false },
                title = { Text("Đăng ký tài khoản") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = regFullName,
                            onValueChange = { regFullName = it; dialogError = null },
                            label = { Text("Họ và tên *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = regEmail,
                            onValueChange = { regEmail = it; dialogError = null },
                            label = { Text("Email *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = regPhone,
                            onValueChange = { regPhone = it; dialogError = null },
                            label = { Text("Số điện thoại *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = regPassword,
                            onValueChange = { regPassword = it; dialogError = null },
                            label = { Text("Mật khẩu (tối thiểu 6 ký tự) *") },
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true
                        )

                        Text("Vai trò:", style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("STAFF" to "Staff", "BARISTA" to "Pha chế", "ADMIN" to "Admin").forEach { (roleKey, roleLabel) ->
                                FilterChip(
                                    selected = regRole == roleKey,
                                    onClick = { regRole = roleKey },
                                    label = { Text(roleLabel) }
                                )
                            }
                        }

                        if (dialogError != null || errorMessage != null) {
                            Text(
                                text = dialogError ?: errorMessage.orEmpty(),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (regFullName.isBlank() || regEmail.isBlank() || regPhone.isBlank() || regPassword.isBlank()) {
                                dialogError = "Vui lòng nhập đầy đủ họ tên, email, sđt và mật khẩu!"
                                return@Button
                            }
                            if (regPassword.length < 6) {
                                dialogError = "Mật khẩu phải có ít nhất 6 ký tự!"
                                return@Button
                            }
                            if (viewModel != null) {
                                viewModel.signUp(
                                    fullName = regFullName,
                                    email = regEmail,
                                    phone = regPhone,
                                    password = regPassword,
                                    role = regRole
                                ) { user ->
                                    showRegisterDialog = false
                                    onLoginUserSuccess(user)
                                }
                            } else {
                                dialogError = "Đăng ký không khả dụng trong chế độ xem trước."
                            }
                        },
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Đăng ký")
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showRegisterDialog = false },
                        enabled = !isLoading
                    ) {
                        Text("Hủy")
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    CoffeeShopManagementSystemTheme {
        LoginScreen()
    }
}
