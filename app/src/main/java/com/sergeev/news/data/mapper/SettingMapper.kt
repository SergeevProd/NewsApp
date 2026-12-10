package com.sergeev.news.data.mapper

import com.sergeev.news.domain.entity.RefreshConfig
import com.sergeev.news.domain.entity.Settings

fun Settings.toRefreshSetting(): RefreshConfig {
    return RefreshConfig(language, interval, wifiOnly)
}