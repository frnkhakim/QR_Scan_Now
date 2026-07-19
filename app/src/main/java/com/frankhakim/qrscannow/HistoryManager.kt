package com.frankhakim.qrscannow

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HistoryManager(
    private val context: Context
) {

    private val prefs =
        context.getSharedPreferences(
            "history",
            Context.MODE_PRIVATE
        )

    fun save(result: String) {

        val history = getHistory().toMutableList()

        history.add(0, ScanHistory(text = result, date = System.currentTimeMillis()))

        val json =
            Gson().toJson(history)

        prefs.edit()
            .putString("items", json)
            .apply()
    }

    fun getHistory(): List<ScanHistory> {

        val json =
            prefs.getString(
                "items",
                null
            ) ?: return emptyList()

        val type =
            object :
                TypeToken<List<ScanHistory>>() {}.type

        return Gson().fromJson(
            json,
            type
        )
    }
}