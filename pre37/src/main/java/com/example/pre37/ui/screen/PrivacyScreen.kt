package com.example.pre37.ui.screen

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pre37.R
import com.example.pre37.ui.components.AppBar
import com.example.pre37.ui.navigation.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.InetAddress

@Composable
fun PrivacyScreen() {
    val context = LocalContext.current

    val ipAddress = remember {
        getLocalIpAddress(context)
    }

    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = { AppBar(name = stringResource(Screen.Privacy.resourceId)) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(R.string.privacy_local_network_permission_hint))

            Button(onClick = {
                coroutineScope.launch {
                    ipAddress?.let { sendLocalNetworkMessage(it) }
                }
            }) {
                Text(stringResource(R.string.privacy_local_network_permission_button))
            }
        }
    }
}

suspend fun sendLocalNetworkMessage(
    address: String
): String = withContext(Dispatchers.IO) {
    try {
        DatagramSocket().use { socket ->
            val message = "Hello from Android!".toByteArray()

            val packet = DatagramPacket(
                message,
                message.size,
                InetAddress.getByName(address),
                9999
            )

            socket.send(packet)
        }

        "Message sent successfully"
    } catch (e: IOException) {
        e.toString()
    } catch (e: SecurityException) {
        e.toString()
    }
}

fun getLocalIpAddress(context: Context): String? {
    val manager = context.getSystemService(ConnectivityManager::class.java)
    val network = manager.activeNetwork ?: return null
    val capabilities = manager.getNetworkCapabilities(network) ?: return null

    if (!capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
        return null
    }

    return manager.getLinkProperties(network)
        ?.linkAddresses
        ?.map { it.address }
        ?.filterIsInstance<Inet4Address>()
        ?.firstOrNull()
        ?.hostAddress
}