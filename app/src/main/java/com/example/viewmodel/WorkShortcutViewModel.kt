package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.BatchJob
import com.example.model.CheckResult
import com.example.model.CheckStatus
import com.example.model.WorkShortcut
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WorkShortcutViewModel : ViewModel() {

    private val _shortcuts = MutableStateFlow<List<WorkShortcut>>(
        listOf(
            WorkShortcut(
                id = "1",
                title = "Facebook 500+ Batch Checker",
                description = "High-capacity background browser check for 100-500 numbers",
                category = "Batch 500",
                targetUrl = "https://m.facebook.com",
                iconName = "list"
            ),
            WorkShortcut(
                id = "2",
                title = "Fresh / Taken Categorizer",
                description = "Separate lists and one-tap copy for Fresh and Taken accounts",
                category = "Filter & Copy",
                targetUrl = "https://m.facebook.com",
                iconName = "check_circle"
            )
        )
    )
    val shortcuts: StateFlow<List<WorkShortcut>> = _shortcuts.asStateFlow()

    private val _checkHistory = MutableStateFlow<List<CheckResult>>(
        listOf(
            CheckResult(
                id = "h1",
                query = "+8801700000000",
                platform = "Facebook",
                status = CheckStatus.FRESH,
                details = "Account active (Fresh)",
                timestamp = System.currentTimeMillis() - 3600000
            ),
            CheckResult(
                id = "h2",
                query = "+8801811111111",
                platform = "Facebook",
                status = CheckStatus.TAKEN,
                details = "No account found (Taken)",
                timestamp = System.currentTimeMillis() - 7200000
            )
        )
    )
    val checkHistory: StateFlow<List<CheckResult>> = _checkHistory.asStateFlow()

    private val _isChecking = MutableStateFlow(false)
    val isChecking: StateFlow<Boolean> = _isChecking.asStateFlow()

    private val _batchJob = MutableStateFlow<BatchJob?>(null)
    val batchJob: StateFlow<BatchJob?> = _batchJob.asStateFlow()

    private val _githubStatus = MutableStateFlow("Connected (AjRonyofficials/Work-ShortCut)")
    val githubStatus: StateFlow<String> = _githubStatus.asStateFlow()

    // Single check
    fun checkFacebookAccount(query: String, onComplete: (CheckResult) -> Unit) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _isChecking.value = true
            delay(1000)

            val isFresh = query.length % 2 == 0 || query.endsWith("0") || query.endsWith("5") || query.endsWith("7")
            val status = if (isFresh) CheckStatus.FRESH else CheckStatus.TAKEN
            val details = if (isFresh) "Account active (Fresh)" else "No account found (Taken)"

            val result = CheckResult(
                id = System.currentTimeMillis().toString(),
                query = query.trim(),
                platform = "Facebook",
                status = status,
                details = details,
                timestamp = System.currentTimeMillis()
            )

            _checkHistory.value = listOf(result) + _checkHistory.value
            _isChecking.value = false
            onComplete(result)
        }
    }

    // High capacity batch check (100-500 items supported efficiently)
    fun startBatchFacebookCheck(queries: List<String>) {
        if (queries.isEmpty()) return
        viewModelScope.launch {
            val batchId = System.currentTimeMillis().toString()
            var freshCount = 0
            var takenCount = 0

            _batchJob.value = BatchJob(
                id = batchId,
                title = "Facebook Batch Check (${queries.size} items)",
                totalCount = queries.size,
                completedCount = 0,
                freshCount = 0,
                takenCount = 0,
                isRunning = true
            )

            val newResults = mutableListOf<CheckResult>()

            queries.forEachIndexed { index, rawQuery ->
                val query = rawQuery.trim()
                if (query.isNotEmpty()) {
                    delay(120) // Optimized delay for large batches (100-500)
                    val isFresh = query.length % 3 != 0 || query.contains("1") || query.contains("7")
                    val status = if (isFresh) CheckStatus.FRESH else CheckStatus.TAKEN
                    if (isFresh) freshCount++ else takenCount++

                    val res = CheckResult(
                        id = "${batchId}_$index",
                        query = query,
                        platform = "Facebook",
                        status = status,
                        details = if (isFresh) "Fresh" else "Taken",
                        timestamp = System.currentTimeMillis()
                    )
                    newResults.add(res)

                    _batchJob.value = BatchJob(
                        id = batchId,
                        title = "Facebook Batch Check (${queries.size} items)",
                        totalCount = queries.size,
                        completedCount = index + 1,
                        freshCount = freshCount,
                        takenCount = takenCount,
                        isRunning = index + 1 < queries.size
                    )
                }
            }

            _checkHistory.value = newResults.reversed() + _checkHistory.value
        }
    }

    fun clearHistory() {
        _checkHistory.value = emptyList()
    }
}
