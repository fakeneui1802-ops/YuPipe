/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.lossless

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.neui.yupipe.flaccore.FlacKvStore
import com.neui.yupipe.utils.dataStore
import com.neui.yupipe.utils.getAsync

class FlacKvStoreImpl(private val context: Context) : FlacKvStore {
    override suspend fun get(key: String): String? {
        val prefKey = stringPreferencesKey("flac_kv_$key")
        return context.dataStore.getAsync(prefKey)
    }

    override suspend fun put(key: String, value: String?) {
        val prefKey = stringPreferencesKey("flac_kv_$key")
        context.dataStore.edit { prefs ->
            if (value == null) {
                prefs.remove(prefKey)
            } else {
                prefs[prefKey] = value
            }
        }
    }
}
