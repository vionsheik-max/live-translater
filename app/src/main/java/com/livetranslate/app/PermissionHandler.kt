package com.livetranslate.app

import android.app.Activity
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class PermissionHandler(private val activity: Activity) {

    // Result launchers for permissions
    private val requestMediaProjectionLauncher: ActivityResultLauncher<Intent> =
        activity.registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                // MediaProjection granted - start capture service
                val intent = result.data
                val resultCode = resultCode
                // Pass to capture manager
            }
        }

    /** Request the system overlay permission */
    fun requestSystemOverlayPermission(
        onGranted: () -> Unit,
        onDenied: () -> Unit
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(activity)) {
                val intent = android.content.Intent(
                    android.settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    android.net.Uri.parse("package:" + activity.packageName)
                )
                // Would be launched via activityResultLauncher
            } else {
                onGranted()
            }
        } else {
            onGranted()
        }
    }

    /** Request MediaProjection permission */
    fun requestMediaProjection(
        requestCode: Int,
        onGranted: (resultCode: Int, data: Intent?) -> Unit
    ) {
        val mediaProjectionIntent = activity.getPackageManager()
            .createScreenCaptureIntent()
        requestMediaProjectionLauncher.launch(mediaProjectionIntent)
    }

    /** Check if foreground service permission is granted */
    fun isForegroundServicePermissionGranted(): Boolean {
        return ContextCompat.checkSelfPermission(
            activity,
            "android.permission.FOREGROUND_SERVICE"
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    /** Request foreground service permission */
    fun requestForegroundServicePermission(
        onGranted: () -> Unit,
        onDenied: () -> Unit
    ) {
        // Implementation would use ActivityResultContracts
        // For now, check and request
    }
}