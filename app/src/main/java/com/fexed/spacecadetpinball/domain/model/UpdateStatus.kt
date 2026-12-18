package com.fexed.spacecadetpinball.domain.model

sealed interface UpdateStatus {
    data object Unknown : UpdateStatus
    data object UpToDate : UpdateStatus
    data class Available(val tag: String, val downloadUrl: String?) : UpdateStatus
}
