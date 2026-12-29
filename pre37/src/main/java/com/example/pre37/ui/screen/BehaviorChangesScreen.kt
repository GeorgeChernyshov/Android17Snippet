package com.example.pre37.ui.screen

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import com.example.pre37.R
import com.example.pre37.ui.components.AppBar
import com.example.pre37.ui.navigation.Screen
import com.example.pre37.ui.theme.ThemePreviewWrapper

@Composable
fun BehaviorChangesScreen(onNextClick: () -> Unit) {
    val staticString = produceState(STATIC_STRING)  {
        val field = Class.forName("com.example.pre37.ui.screen.BehaviorChangesScreenKt")
            .getDeclaredField("STATIC_STRING")

        try {
            field.isAccessible = true
            field.set(null, "This string was illegally modified via reflection")
        } catch (e: Exception) {
            Log.e("Android17Snippet", e.message.orEmpty())
        }

        value = field.get(null) as String
    }

    Scaffold(
        topBar = { AppBar(name = stringResource(Screen.BehaviorChanges.resourceId)) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(staticString.value)

            Button(onClick = onNextClick) {
                Text(stringResource(R.string.button_next))
            }
        }
    }
}

@Composable
@Preview
@PreviewWrapper(ThemePreviewWrapper::class)
fun BehaviorChangesScreenPreview() {
    BehaviorChangesScreen(onNextClick = {})
}

const val STATIC_STRING = "This is a const string that cannot be changed"