package com.example.mindmuscle.components

import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindmuscle.R
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTabTopBar(onLogoutClick: () -> Unit) {
    TopAppBar(
        modifier = Modifier.height(80.dp),
        expandedHeight = 64.dp,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = BgPrimary),
        title = {
            Text(
                text = stringResource(R.string.brand_name),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = AccentCyan,
                letterSpacing = 0.5.sp
            )
        },
        actions = {
            IconButton(onClick = onLogoutClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = stringResource(R.string.cd_main_logout),
                    tint = TextSecondary
                )
            }
        }
    )
}

@Composable
fun LogoutConfirmationDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onConfirmLogout: () -> Unit
) {
    if (!visible) return
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCard,
        title = { Text(stringResource(R.string.main_logout_title), color = TextPrimary) },
        text = { Text(stringResource(R.string.main_logout_message), color = TextSecondary) },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmLogout()
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.main_logout_confirm), color = Color(0xFFEF5350))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.main_logout_cancel), color = AccentCyan)
            }
        }
    )
}
