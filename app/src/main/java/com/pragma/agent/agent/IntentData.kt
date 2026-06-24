package com.pragma.agent.agent

data class IntentData(
    val action: ActionType,
    val target: String,
    val parameters: Map<String, String> = emptyMap(),
    val rawInput: String = ""
)

enum class ActionType {
    CREATE_WIDGET,
    OPTIMIZE_DEVICE,
    SCHEDULE_TASK,
    QUERY_STATUS,
    UNKNOWN
}
