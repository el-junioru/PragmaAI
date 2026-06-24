package com.pragma.agent.widget

import androidx.glance.appwidget.GlanceAppWidgetReceiver

class WidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: PragmaGlanceWidget = PragmaGlanceWidget()
}
