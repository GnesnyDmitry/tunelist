package dev.gnesny.tunelist.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class Debouncer(
    private val coroutineScope: CoroutineScope,
    private val delay: Long = CLICK_DEBOUNCE_MS,
) {
    private var job: Job? = null
    private var available = true

    fun onClick(action: () -> Unit) {
        if (available) {
            available = false
            job?.cancel()
            job = coroutineScope.launch {
                action()
                delay(delay)
                available = true
            }
        }
    }
}

fun <T> debounce(
    delayMillis: Long = ACTION_DEBOUNCE_MS,
    coroutineScope: CoroutineScope,
    deferredUsing: Boolean = false,
    action: (T) -> Unit,
): (T) -> Unit {
    var debounceJob: Job? = null
    return { param: T ->
        if (deferredUsing) {
            debounceJob?.cancel()
        }
        if (debounceJob?.isCompleted != false || deferredUsing) {
            debounceJob = coroutineScope.launch {
                delay(delayMillis)
                action(param)
            }
        }
    }
}
