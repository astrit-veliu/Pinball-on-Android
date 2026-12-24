package com.fexed.spacecadetpinball.ui.util

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

suspend fun Flow<Boolean>.collectLatestVisible(block: suspend () -> Unit) {
    collectLatest { visible -> if (visible) block() }
}
