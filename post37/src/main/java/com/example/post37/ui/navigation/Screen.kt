package com.example.post37.ui.navigation

import androidx.annotation.StringRes
import com.example.post37.R
import kotlinx.serialization.Serializable

@Serializable
sealed class Screen(val route: String, @StringRes val resourceId: Int) {

    @Serializable
    data object BackgroundAudio : Screen(
        route = "backgroundAudio",
        resourceId = R.string.label_background_audio
    )

    @Serializable
    data object BehaviorChanges : Screen(
        route = "behaviorChanges",
        resourceId = R.string.label_behavior_changes
    )

    @Serializable
    data object MessageQueue : Screen(
        route = "messageQueue",
        resourceId = R.string.label_message_queue
    )

    @Serializable
    data object Privacy : Screen(
        route = "privacy",
        resourceId = R.string.label_privacy
    )
}