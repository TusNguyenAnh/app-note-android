package com.example.myflynote.ui.paywall

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myflynote.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GooglePlayPaymentSheet(
    summary: String,
    onClose: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PaymentSheetHeader(onClose = onClose)
            HorizontalDivider(color = Color(0xFFE5E7EB))
            PaymentSheetHero(summary = summary)
            HorizontalDivider(color = Color(0xFFE5E7EB))
            PaymentMethodItem(label = stringResource(R.string.payment_method_redeem))
            PaymentMethodItem(label = stringResource(R.string.payment_method_card))
            PaymentMethodItem(label = stringResource(R.string.payment_method_shopeepay))
            PaymentMethodItem(label = stringResource(R.string.payment_method_momo))
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PaymentSheetHeader(onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.payment_sheet_brand),
            color = Color(0xFF3C4043),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        IconButton(
            onClick = onClose,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.close),
                tint = Color(0xFF3C4043),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun PaymentSheetHero(summary: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_shield_check),
            contentDescription = null,
            tint = Color(0xFF1A73E8),
            modifier = Modifier
                .size(44.dp)
                .align(Alignment.CenterHorizontally)
        )
        Text(
            text = stringResource(R.string.payment_sheet_title),
            color = Color(0xFF202124),
            fontSize = 19.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = stringResource(R.string.payment_sheet_account),
            color = Color(0xFF5F6368),
            fontSize = 14.sp
        )
        Text(
            text = summary,
            color = Color(0xFF202124),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = stringResource(R.string.payment_sheet_description),
            color = Color(0xFF5F6368),
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
    }
}

@Composable
private fun PaymentMethodItem(label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_shield_check),
            contentDescription = null,
            tint = Color(0xFF5F6368),
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            color = Color(0xFF202124),
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal
        )
    }
}
