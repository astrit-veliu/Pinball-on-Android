package com.fexed.spacecadetpinball.ui.settings.model

sealed interface UpdateState {

    data object Unknown : UpdateState

    data object UpToDate : UpdateState

    data class Available(val tag: String, val downloadUrl: String?) : UpdateState
}