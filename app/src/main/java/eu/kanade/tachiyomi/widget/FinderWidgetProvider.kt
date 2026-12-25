package eu.kanade.tachiyomi.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.LocaleList
import android.widget.RemoteViews
import androidx.appcompat.app.AppCompatDelegate
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.ui.main.MainActivity

class FinderWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val views = createRemoteViews(context)
        appWidgetIds.forEach { appWidgetId ->
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    private fun createRemoteViews(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_finder)
        val hints = localizedContext(context).resources.getStringArray(R.array.finder_widget_hints)
        views.setTextViewText(R.id.finder_widget_title, hints.random())
        val searchIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_SEARCH,
            finderIntent(context, ACTION_FINDER_SEARCH),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val voiceIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_VOICE,
            finderIntent(context, ACTION_FINDER_VOICE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        views.setOnClickPendingIntent(R.id.finder_widget_root, searchIntent)
        views.setOnClickPendingIntent(R.id.finder_widget_title, searchIntent)
        views.setOnClickPendingIntent(R.id.finder_widget_search_icon, searchIntent)
        views.setOnClickPendingIntent(R.id.finder_widget_mic, voiceIntent)
        return views
    }

    private fun localizedContext(context: Context): Context {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (locales.isEmpty) return context
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocales(LocaleList.forLanguageTags(locales.toLanguageTags()))
        return context.createConfigurationContext(configuration)
    }

    private fun finderIntent(context: Context, intentAction: String): Intent {
        return Intent(context, MainActivity::class.java).apply {
            action = intentAction
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
    }

    companion object {
        const val ACTION_FINDER_SEARCH = "eu.kanade.tachiyomi.action.FINDER_SEARCH"
        const val ACTION_FINDER_VOICE = "eu.kanade.tachiyomi.action.FINDER_VOICE"

        private const val REQUEST_CODE_SEARCH = 1
        private const val REQUEST_CODE_VOICE = 2

        fun updateWidgets(context: Context) {
            val appContext = context.applicationContext
            val appWidgetManager = AppWidgetManager.getInstance(appContext)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(
                ComponentName(appContext, FinderWidgetProvider::class.java),
            )
            if (appWidgetIds.isNotEmpty()) {
                FinderWidgetProvider().onUpdate(appContext, appWidgetManager, appWidgetIds)
            }
        }
    }
}
