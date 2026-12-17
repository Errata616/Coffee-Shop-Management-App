package com.example.coffeeshopmanagementsystem.feature.kitchen_payment.ui.payment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.coffeeshopmanagementsystem.core.theme.CoffeeShopManagementSystemTheme
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.util.KitchenPaymentFormatters
import com.example.coffeeshopmanagementsystem.feature.kitchen_payment.util.VietQrAccountConfig

/**
 * Hiển thị mã VietQR động bằng Coil AsyncImage theo đúng quy chuẩn PROJECT_RULES.md:
 * https://img.vietqr.io/image/<BANK_ID>-<ACCOUNT_NO>-compact2.png?amount=<AMOUNT>&addInfo=<ORDER_CODE>
 */
@Composable
fun VietQrSection(
    qrImageUrl: String,
    amount: Double,
    orderCode: String,
    accountConfig: VietQrAccountConfig,
    modifier: Modifier = Modifier
) {
    var reloadNonce by remember { mutableIntStateOf(0) }
    var isLoading by remember(qrImageUrl, reloadNonce) { mutableStateOf(true) }
    var isError by remember(qrImageUrl, reloadNonce) { mutableStateOf(false) }

    val effectiveUrl = remember(qrImageUrl, reloadNonce) {
        if (reloadNonce == 0) qrImageUrl else "$qrImageUrl&retry=$reloadNonce"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Quét mã VietQR để thanh toán",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Số tiền và nội dung chuyển khoản được tự động điền sẵn",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .size(260.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = effectiveUrl,
                    contentDescription = "Mã VietQR cho đơn $orderCode",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(252.dp)
                        .padding(4.dp),
                    onLoading = {
                        isLoading = true
                        isError = false
                    },
                    onSuccess = {
                        isLoading = false
                        isError = false
                    },
                    onError = {
                        isLoading = false
                        isError = true
                    }
                )

                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }

                if (isError) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Không tải được mã QR.\nKiểm tra kết nối mạng.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(onClick = { reloadNonce++ }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Tải lại mã QR")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(10.dp))

            QrInfoRow(label = "Ngân hàng", value = "${accountConfig.bankDisplayName} (${accountConfig.bankId})")
            QrInfoRow(label = "Số tài khoản", value = accountConfig.accountNo)
            QrInfoRow(label = "Chủ tài khoản", value = accountConfig.accountName)
            QrInfoRow(label = "Nội dung CK", value = orderCode.ifBlank { "CAFEPOS" }, highlight = true)
            QrInfoRow(
                label = "Số tiền",
                value = KitchenPaymentFormatters.formatVnd(amount),
                highlight = true
            )
        }
    }
}

@Composable
private fun QrInfoRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
fun VietQrSectionPreview() {
    CoffeeShopManagementSystemTheme {
        VietQrSection(
            qrImageUrl = "",
            amount = 60000.0,
            orderCode = "HD-001",
            accountConfig = VietQrAccountConfig()
        )
    }
}
