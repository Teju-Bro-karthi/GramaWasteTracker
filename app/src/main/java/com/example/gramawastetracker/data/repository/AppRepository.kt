package com.example.gramawastetracker.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.gramawastetracker.data.model.BlackspotReport
import com.example.gramawastetracker.data.model.TractorLocation
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class AppRepository(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("grama_waste_tracker", Context.MODE_PRIVATE)

    private var _tractorLocation: TractorLocation? = null
    private var _blackspots: MutableList<BlackspotReport> = mutableListOf()

    init {
        loadBlackspots()
    }

    fun getTractorLocation(): TractorLocation? = _tractorLocation

    fun updateTractorLocation(location: TractorLocation) {
        _tractorLocation = location
    }

    fun observeBlackspots(): List<BlackspotReport> = _blackspots.toList()

    fun getBlackspotById(id: String): BlackspotReport? = _blackspots.find { it.id == id }

    fun reportBlackspot(report: BlackspotReport): Boolean {
        return try {
            _blackspots.add(report)
            saveBlackspots()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun updateBlackspotStatus(id: String, status: String): Boolean {
        return try {
            val index = _blackspots.indexOfFirst { it.id == id }
            if (index >= 0) {
                _blackspots[index] = _blackspots[index].copy(status = status)
                saveBlackspots()
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    fun savePhotoLocally(photoFile: File, reportId: String): String {
        val destDir = File(context.filesDir, "blackspot_photos")
        if (!destDir.exists()) destDir.mkdirs()
        val destFile = File(destDir, "${reportId}.jpg")
        photoFile.copyTo(destFile, overwrite = true)
        return destFile.absolutePath
    }

    private fun loadBlackspots() {
        val json = prefs.getString("blackspots", null) ?: return
        try {
            val array = JSONArray(json)
            _blackspots.clear()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                _blackspots.add(
                    BlackspotReport(
                        id = obj.getString("id"),
                        latitude = obj.getDouble("latitude"),
                        longitude = obj.getDouble("longitude"),
                        photoUrl = obj.optString("photoUrl", ""),
                        description = obj.optString("description", ""),
                        reportedBy = obj.optString("reportedBy", ""),
                        timestamp = obj.getLong("timestamp"),
                        status = obj.optString("status", "pending")
                    )
                )
            }
        } catch (_: Exception) {
        }
    }

    private fun saveBlackspots() {
        try {
            val array = JSONArray()
            for (report in _blackspots) {
                val obj = JSONObject()
                obj.put("id", report.id)
                obj.put("latitude", report.latitude)
                obj.put("longitude", report.longitude)
                obj.put("photoUrl", report.photoUrl)
                obj.put("description", report.description)
                obj.put("reportedBy", report.reportedBy)
                obj.put("timestamp", report.timestamp)
                obj.put("status", report.status)
                array.put(obj)
            }
            prefs.edit().putString("blackspots", array.toString()).apply()
        } catch (_: Exception) {
        }
    }
}
