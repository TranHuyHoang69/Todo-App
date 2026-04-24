package com.example.room_navigation.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.room_navigation.model.FilteredType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

//tạo dataStore instance
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences @Inject constructor(
    private val context: Context
){
    companion object{
        val FILTER_KEY = stringPreferencesKey("filter_type")
    }

    //đọc filter đã lưu
    val filterFlow: Flow<FilteredType> = context.dataStore.data.map {prefs ->
        when(prefs[FILTER_KEY]){
            "DONE" -> FilteredType.DONE
            "TODO" -> FilteredType.TODO
            else -> FilteredType.ALL
        }
    }

    //lưu filter
    suspend fun saveFilter(filter: FilteredType){
        context.dataStore.edit { prefs ->
            prefs[FILTER_KEY] = filter.name
        }
    }
}