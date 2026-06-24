package com.pragma.agent.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontFamily
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.util.Calendar

class PragmaGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val now = Calendar.getInstance()
            val hour = now.get(Calendar.HOUR_OF_DAY).let { if (it < 10) "0$it" else "$it" }
            val minute = now.get(Calendar.MINUTE).let { if (it < 10) "0$it" else "$it" }

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(Color(0xFF000000)))
                    .padding(all = 12),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$hour:$minute",
                        style = TextStyle(
                            color = ColorProvider(Color(0xFF00FF9D)),
                            fontFamily = FontFamily.Monospace
                        )
                    )
                    Spacer(modifier = GlanceModifier.width(width = 8))
                    Column {
                        Text(
                            text = "pragma",
                            style = TextStyle(
                                color = ColorProvider(Color(0xFF888888)),
                                fontFamily = FontFamily.Monospace
                            )
                        )
                        Text(
                            text = "agent",
                            style = TextStyle(
                                color = ColorProvider(Color(0xFF444444)),
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun updateAll(context: Context) {
        val manager = GlanceAppWidgetManager(context)
        val ids = manager.getGlanceIds(PragmaGlanceWidget::class.java)
        ids.forEach { id -> update(context, id) }
    }
}
