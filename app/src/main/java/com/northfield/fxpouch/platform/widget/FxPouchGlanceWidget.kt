package com.northfield.fxpouch.platform.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.fxpouch.MainActivity
import com.northfield.fxpouch.R
import com.northfield.fxpouch.data.local.AppPreferences
import com.northfield.fxpouch.data.local.PreferencesStore
import com.northfield.fxpouch.domain.model.CurrencyCatalog

class FxPouchGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = runCatching {
            PreferencesStore(context).getSnapshot()
        }.getOrDefault(AppPreferences())

        provideContent {
            GlanceTheme {
                WidgetContent(context = context, prefs = snapshot)
            }
        }
    }

    @Composable
    private fun WidgetContent(context: Context, prefs: AppPreferences) {
        val tripTitle = prefs.widgetTripName.ifBlank {
            context.getString(R.string.widget_empty_trip)
        }
        val symbol = CurrencyCatalog.symbolFor(prefs.widgetCurrencyCode)
        val allowanceText = if (prefs.widgetTripName.isBlank()) {
            context.getString(R.string.widget_tap_to_start)
        } else {
            "$symbol%.0f %s".format(prefs.widgetAllowanceLocal, prefs.widgetCurrencyCode)
        }
        val rateText = "1 ${prefs.widgetHomeCurrency} = %.2f ${prefs.widgetCurrencyCode}".format(
            prefs.widgetMidRate,
        )

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFFF9F6F0))
                .padding(14.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tripTitle,
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF0F766E)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            Text(
                text = context.getString(R.string.widget_daily_allowance_label),
                style = TextStyle(
                    color = ColorProvider(Color(0xFF524B42)),
                    fontSize = 11.sp,
                ),
            )
            Text(
                text = allowanceText,
                style = TextStyle(
                    color = ColorProvider(Color(0xFF181613)),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.height(6.dp))
            Text(
                text = if (prefs.widgetTripName.isBlank()) {
                    context.getString(R.string.app_name)
                } else {
                    "$rateText • ${"%.1f".format(prefs.widgetRunwayDays)}d"
                },
                style = TextStyle(
                    color = ColorProvider(Color(0xFF524B42)),
                    fontSize = 11.sp,
                ),
            )
        }
    }
}

class FxPouchWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FxPouchGlanceWidget()
}
