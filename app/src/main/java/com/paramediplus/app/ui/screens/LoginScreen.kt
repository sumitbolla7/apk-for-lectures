package com.paramediplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paramediplus.app.ParamediPlusApp
import com.paramediplus.app.data.network.ApiClient
import com.paramediplus.app.ui.theme.Primary
import com.paramediplus.app.ui.theme.Secondary
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

private fun parseApiError(e: Exception): String {
    if (e is HttpException) {
        val body = e.response()?.errorBody()?.string()
        if (!body.isNullOrBlank()) {
            try { return JSONObject(body).optString("error", "Request failed (${e.code()})") }
            catch (_: Exception) { return body }
        }
        return when (e.code()) {
            401 -> "Invalid OTP. Tap Send OTP first, then use 123456."
            else -> "Server error (${e.code()}). Is start-api.bat running?"
        }
    }
    val msg = e.message ?: ""
    return if (msg.contains("Failed to connect", true) || msg.contains("Connection", true))
        "Cannot reach server (Target: ${com.paramediplus.app.BuildConfig.API_BASE_URL}). Run start-api.bat, keep it open, and set API_BASE_URL in apps/android/local.properties to your PC Wi-Fi IP (physical phone) or 10.0.2.2 (emulator), then rebuild."
    else msg.ifBlank { "Login failed" }
}

@Composable
fun LoginScreen(onLoggedIn: () -> Unit) {
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var step by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val store = (LocalContext.current.applicationContext as ParamediPlusApp).sessionStore

    Column(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxWidth().height(200.dp)
                .background(Brush.horizontalGradient(listOf(Primary, Secondary))),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Paramedi Plus", color = MaterialTheme.colorScheme.onPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Secure login", color = MaterialTheme.colorScheme.onPrimary.copy(0.85f))
            }
        }
        Card(
            Modifier.fillMaxWidth().offset(y = (-24).dp).padding(horizontal = 20.dp),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            elevation = CardDefaults.cardElevation(8.dp),
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (step == 0) {
                    OutlinedTextField(value = phone, onValueChange = { phone = it.filter { c -> c.isDigit() } }, label = { Text("Mobile number") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Button(onClick = {
                        scope.launch {
                            loading = true; error = null
                            try { ApiClient.api.sendOtp(mapOf("phone" to phone)); step = 1 }
                            catch (e: Exception) { error = parseApiError(e) }
                            loading = false
                        }
                    }, enabled = phone.length >= 10 && !loading, modifier = Modifier.fillMaxWidth()) { Text("Send OTP") }
                } else {
                    OutlinedTextField(value = otp, onValueChange = { otp = it.filter { c -> c.isDigit() } }, label = { Text("Enter OTP (dev: 123456)") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        scope.launch {
                            loading = true; error = null
                            try {
                                val res = ApiClient.api.verifyOtp(mapOf("phone" to phone, "code" to otp, "deviceId" to store.deviceId()))
                                store.saveTokens(res.accessToken, res.refreshToken)
                                onLoggedIn()
                            } catch (e: Exception) { error = parseApiError(e) }
                            loading = false
                        }
                    }, enabled = otp.length >= 4 && !loading, modifier = Modifier.fillMaxWidth()) { Text("Verify & Login") }
                    TextButton(onClick = { step = 0; otp = "" }) { Text("Change number") }
                    OutlinedButton(onClick = {
                        scope.launch {
                            loading = true; error = null
                            try {
                                ApiClient.api.sendOtp(mapOf("phone" to phone))
                                val res = ApiClient.api.verifyOtp(mapOf("phone" to phone, "code" to "123456", "deviceId" to store.deviceId()))
                                store.saveTokens(res.accessToken, res.refreshToken)
                                onLoggedIn()
                            } catch (e: Exception) { error = parseApiError(e) }
                            loading = false
                        }
                    }, enabled = phone.length >= 10 && !loading, modifier = Modifier.fillMaxWidth()) { Text("Quick dev login") }
                }
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}
