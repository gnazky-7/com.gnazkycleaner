package com.gnazkycleaner

import android.app.Application
import com.gnazkycleaner.utils.AppContextHolder
import com.gnazkycleaner.utils.LocaleManager

class GnazkyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContextHolder.context = this
        val saved = LocaleManager.currentLocale()
        LocaleManager.applyLocale(this, saved)
    }
}
