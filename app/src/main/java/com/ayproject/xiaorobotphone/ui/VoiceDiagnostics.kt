package com.ayproject.xiaorobotphone.ui

// Both Logcat and the on-screen trace receive these events. Keep speech out of both.
internal enum class SpeechInput {
    SYSTEM, WHISPER, VOLC;

    fun diagnostic(length: Int): String = "speech source=$name len=$length"
}

internal enum class StopSource { SYSTEM, WHISPER, VOLC, LOCAL, MODEL, BUTTON }
