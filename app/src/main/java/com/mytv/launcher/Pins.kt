package com.mytv.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable

/** Приложение на плитке: иконка и название берутся из системы. */
class AppEntry(val pkg: String, val label: String, val icon: Drawable, val intent: Intent)

object Apps {
    fun resolve(pm: PackageManager, pkg: String): AppEntry? {
        val intent = pm.getLaunchIntentForPackage(pkg) ?: return null
        val info = intent.resolveActivityInfo(pm, 0) ?: return null
        return AppEntry(pkg, info.loadLabel(pm).toString(), info.loadIcon(pm), intent)
    }
}

/** Список закреплённых приложений. Пока пользователь ничего не менял — берутся приложения по умолчанию. */
class PinStore(context: Context) {
    private val prefs = context.getSharedPreferences("pins", Context.MODE_PRIVATE)

    // В каждой группе на плитку попадает первое установленное приложение.
    // YouTube — это SmartTube (пакеты не подтверждены; установим на этапе 3).
    private val defaultGroups = listOf(
        listOf("com.teamsmart.videomanager.tv", "com.liskovsoft.smarttubetv.beta", "com.google.android.youtube.tv"),
        listOf("ru.kinopoisk.yandex.tv"),
        listOf("com.vk.tv"),
        listOf("ru.rutube.app"),
        listOf("org.videolan.vlc")
    )

    fun load(pm: PackageManager): List<AppEntry> {
        val saved = prefs.getString(KEY, null)
        if (saved != null) {
            val list = saved.split(',').filter { it.isNotEmpty() }.mapNotNull { Apps.resolve(pm, it) }
            if (list.isNotEmpty()) return list
        }
        return defaultGroups.mapNotNull { group -> group.firstNotNullOfOrNull { Apps.resolve(pm, it) } }
    }

    fun save(packages: List<String>) {
        if (packages.isEmpty()) prefs.edit().remove(KEY).apply()
        else prefs.edit().putString(KEY, packages.joinToString(",")).apply()
    }

    private companion object {
        const val KEY = "list"
    }
}
