package com.kodequest.app.platform

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kodequest.app.data.Progress
import com.kodequest.app.data.ProgressStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "kodequest")
private val KEY = stringPreferencesKey("progress_json")

/** Menyimpan progres sebagai JSON di Jetpack DataStore. */
class DataStoreProgressStore(private val context: Context) : ProgressStore {
    override val progress: Flow<Progress> = context.dataStore.data.map { Progress.fromJson(it[KEY]) }

    override suspend fun update(transform: (Progress) -> Progress) {
        context.dataStore.edit { prefs ->
            prefs[KEY] = transform(Progress.fromJson(prefs[KEY])).toJson()
        }
    }
}
