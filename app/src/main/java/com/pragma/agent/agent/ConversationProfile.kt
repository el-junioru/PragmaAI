package com.pragma.agent.agent

object ConversationProfile {

    fun buildAcknowledgement(intent: IntentData): String {
        return when (intent.action) {
            ActionType.CREATE_WIDGET ->
                "Perfect! You can now close the app and I'm going to work for it."
            ActionType.OPTIMIZE_DEVICE ->
                "Optimization scheduled. Close the app; I will handle it."
            ActionType.SCHEDULE_TASK ->
                "Task queued. You can close the app and I will execute it."
            ActionType.QUERY_STATUS ->
                "All systems nominal. No pending actions."
            ActionType.UNKNOWN ->
                "Command not recognised. Try: 'make a clock widget', 'optimise', or 'status'."
        }
    }
}
