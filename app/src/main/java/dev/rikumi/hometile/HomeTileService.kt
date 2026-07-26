package dev.rikumi.hometile

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log
import android.widget.Toast

class HomeTileService : TileService() {

    companion object {
        private const val TAG = "HomeTile"
    }

    override fun onTileAdded() {
        super.onTileAdded()
        Log.d(TAG, "onTileAdded")
        qsTile?.state = Tile.STATE_INACTIVE
        qsTile?.updateTile()
    }

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.state = Tile.STATE_INACTIVE
        qsTile?.updateTile()
    }

    override fun onClick() {
        Log.d(TAG, "===== onClick START =====")
        try {
            // 1. Try opening the system device controls panel first
            Log.d(TAG, "Step 1: trying system device controls panel")
            if (tryDeviceControlsPanel()) {
                Log.d(TAG, "===== onClick END (device controls) =====")
                return
            }

            // 2. Google Home
            Log.d(TAG, "Step 2: trying Google Home")
            for (pkg in arrayOf(
                "com.google.android.apps.chromecast.app",
                "com.google.android.apps.home"
            )) {
                val intent = packageManager.getLaunchIntentForPackage(pkg)
                if (intent != null) {
                    Log.d(TAG, "  Found Google Home launcher: $pkg -> ${intent.component}")
                    Log.d(TAG, "  Intent flags: ${intent.flags}, extras: ${intent.extras}")
                    try {
                        startActivityAndCollapse(wrapIntent(intent))
                        Log.d(TAG, "  startActivityAndCollapse SUCCESS")
                    } catch (e: Exception) {
                        Log.e(TAG, "  startActivityAndCollapse FAILED", e)
                    }
                    Log.d(TAG, "===== onClick END (Google Home) =====")
                    return
                } else {
                    Log.d(TAG, "  $pkg not found (launch intent is null)")
                }
            }

            // 3. Xiaomi Home
            Log.d(TAG, "Step 3: trying Xiaomi Home")
            val miHome = packageManager.getLaunchIntentForPackage("com.xiaomi.smarthome")
            if (miHome != null) {
                Log.d(TAG, "  Found Xiaomi Home launcher: ${miHome.component}")
                try {
                    startActivityAndCollapse(wrapIntent(miHome))
                    Log.d(TAG, "  startActivityAndCollapse SUCCESS")
                } catch (e: Exception) {
                    Log.e(TAG, "  startActivityAndCollapse FAILED", e)
                }
                Log.d(TAG, "===== onClick END (Xiaomi Home) =====")
                return
            } else {
                Log.d(TAG, "  Xiaomi Home not found")
            }

            Log.w(TAG, "No home control app available")
            showToast("未找到家居控制应用")
            Log.d(TAG, "===== onClick END (not found) =====")

        } catch (e: Exception) {
            Log.e(TAG, "Unhandled exception in onClick", e)
            showToast("无法打开家居控制")
        }
    }

    private fun tryDeviceControlsPanel(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            Log.d(TAG, "  SDK < 30, skipping device controls")
            return false
        }

        // Only use the standard action; internal Settings activities resolve but fail to display
        val intent = Intent("android.settings.DEVICE_CONTROLS_SETTINGS")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        Log.d(TAG, "  Trying: action=android.settings.DEVICE_CONTROLS_SETTINGS")
        if (intent.resolveActivity(packageManager) != null) {
            Log.d(TAG, "  Resolved, launching")
            try {
                startActivityAndCollapse(wrapIntent(intent))
                Log.d(TAG, "  startActivityAndCollapse SUCCESS")
            } catch (e: Exception) {
                Log.e(TAG, "  startActivityAndCollapse FAILED", e)
            }
            return true
        }

        Log.d(TAG, "  Device controls panel not available on this device")
        return false
    }

    private fun wrapIntent(intent: Intent): PendingIntent {
        // Ensure NEW_TASK flag when launching Activity from Service context
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun showToast(message: String) {
        try {
            Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {}
    }
}
