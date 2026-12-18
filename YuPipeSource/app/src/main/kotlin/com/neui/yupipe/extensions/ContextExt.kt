/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.extensions

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.neui.yupipe.constants.InnerTubeCookieKey
import com.neui.yupipe.constants.YtmSyncKey
import com.neui.yupipe.innertube.utils.hasYouTubeLoginCookie
import com.neui.yupipe.utils.dataStore
import com.neui.yupipe.utils.get

fun Context.isSyncEnabled(): Boolean = dataStore.get(YtmSyncKey, true) && isUserLoggedIn()

fun Context.isUserLoggedIn(): Boolean {
    val cookie = dataStore[InnerTubeCookieKey] ?: ""
    return hasYouTubeLoginCookie(cookie) && isInternetConnected()
}

fun Context.isInternetConnected(): Boolean {
    val connectivityManager = applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val networkCapabilities = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
    return networkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ?: false
}
