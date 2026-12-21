package com.example.myflynote.data

import android.content.Context
import android.util.AtomicFile
import android.util.Log
import com.example.myflynote.model.StartupCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException

internal class FlyNoteStore(context: Context) {
    private val appContext = context.applicationContext
    private val file by lazy {
        AtomicFile(File(appContext.noBackupFilesDir, "startup.json"))
    }
    suspend fun resolve(sessionId: String, hasInternet: Boolean): StartupCase =
        withContext(Dispatchers.IO) {
            synchronized(fileLock) {
                val previous = readLaunch()
                if (previous != null && previous.sessionId == sessionId) {
                    return@synchronized previous.startupCase
                }

                val history = previous?.history ?: LaunchHistory.NEVER_OPENED
                // xử lý case sẽ chạy nếu sau có nhiều case hơn và nhiều thuộc tính phụ thuộc sẽ thêm ở đây
                val startupCase = when (history) {
                    LaunchHistory.NEVER_OPENED ->
                        if (hasInternet) StartupCase.FIRST_OPEN else StartupCase.DIRECT_HOME

                    LaunchHistory.SKIP_NEXT_AD -> StartupCase.DIRECT_HOME
                    LaunchHistory.OPENED ->
                        if (hasInternet) StartupCase.RETURNING_ONLINE else StartupCase.DIRECT_HOME
                }

                // tạo histoty cho lần mở kế tiếp để resolve case cho lần mở kế tiếp
                val nextHistory = if (history == LaunchHistory.NEVER_OPENED && !hasInternet) {
                    LaunchHistory.SKIP_NEXT_AD
                } else {
                    LaunchHistory.OPENED
                }

                writeLaunch(RecordedLaunch(nextHistory, sessionId, startupCase))
                // trả về case trong phiên hiện tại
                startupCase
            }
        }

    private fun readLaunch(): RecordedLaunch? {
        val data = try {
            file.openRead().bufferedReader(Charsets.UTF_8).use { reader ->
                reader.readText()
            }
        } catch (_: FileNotFoundException) {
            return null
        }

        return try {
            val json = JSONObject(data)
            RecordedLaunch(
                history = LaunchHistory.valueOf(json.getString("history")),
                sessionId = json.getString("sessionId"),
                startupCase = StartupCase.valueOf(json.getString("startupCase"))
            )
        } catch (error: JSONException) {
            Log.w(TAG, "Could not read the FlyNote launch record", error)
            null
        } catch (error: IllegalArgumentException) {
            Log.w(TAG, "Could not read the FlyNote launch record", error)
            null
        }
    }

    private fun writeLaunch(launch: RecordedLaunch) {
        val data = JSONObject()
            .put("history", launch.history.name)
            .put("sessionId", launch.sessionId)
            .put("startupCase", launch.startupCase.name)
            .toString()

        val output = file.startWrite()
        try {
            output.write(data.toByteArray(Charsets.UTF_8))
            file.finishWrite(output)
        } catch (error: IOException) {
            file.failWrite(output)
            throw error
        }
    }

    private enum class LaunchHistory {
        NEVER_OPENED,
        SKIP_NEXT_AD,
        OPENED
    }

    private data class RecordedLaunch(
        val history: LaunchHistory,
        val sessionId: String,
        val startupCase: StartupCase
    )

    private companion object {
        const val TAG = "FlyNoteStartupStore"
        val fileLock = Any()
    }
}
