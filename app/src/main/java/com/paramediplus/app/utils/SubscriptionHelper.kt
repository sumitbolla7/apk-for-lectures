package com.paramediplus.app.utils

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object SubscriptionHelper {
    
    @Composable
    fun PremiumTag(isPremium: Boolean, hasSubscription: Boolean) {
        if (isPremium && !hasSubscription) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Premium",
                    modifier = Modifier.size(14.dp),
                    tint = Color(0xFFFFD700) // Gold
                )
                Spacer(Modifier.width(4.dp))
                Text("Premium", color = Color(0xFFFFD700), fontSize = 12.sp)
            }
        }
    }

    fun canAccessContent(isPremium: Boolean, hasSubscription: Boolean): Boolean {
        return !isPremium || hasSubscription
    }
}
