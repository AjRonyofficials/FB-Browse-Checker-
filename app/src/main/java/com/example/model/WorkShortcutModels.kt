package com.example.model

data class WorkShortcut(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val targetUrl: String,
    val iconName: String
)

data class CheckResult(
    val id: String,
    val query: String,
    val platform: String = "Facebook",
    val status: CheckStatus,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class CheckStatus {
    FRESH, // Account active / available / fresh
    TAKEN, // Account not found / taken / inactive
    CHECKING,
    ERROR
}

data class BatchJob(
    val id: String,
    val title: String,
    val totalCount: Int,
    val completedCount: Int,
    val freshCount: Int,
    val takenCount: Int,
    val isRunning: Boolean
)
