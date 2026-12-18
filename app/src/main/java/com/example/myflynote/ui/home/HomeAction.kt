package com.example.myflynote.ui.home

import androidx.annotation.StringRes
import com.example.myflynote.R

internal enum class HomeAction(@StringRes val titleRes: Int) {
    MENU(R.string.home_menu),
    SEARCH(R.string.home_search),
    SYNC(R.string.home_sync),
    PRO(R.string.paywall_title),
    OPTIONS(R.string.home_options),
    ALL(R.string.home_all),
    WORK(R.string.home_work),
    PERSONAL(R.string.home_personal),
    CATEGORIES(R.string.home_categories),
    CREATE_NOTE(R.string.home_create_note),
    CREATE_CHECKLIST(R.string.home_create_checklist),
    CREATE_NEW(R.string.home_create_new),
    INSTALL(R.string.home_install)
}
