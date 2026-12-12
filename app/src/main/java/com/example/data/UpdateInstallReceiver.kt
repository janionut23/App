package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface InstallSessionEvent {
    data class PendingUserAction(val confirmIntent: Intent) : InstallSessionEvent
    data object Success : InstallSessionEvent
    data class Failure(
        val statusCode: Int,
        val rawMessage: String?,
        val friendlyMessage: String
    ) : InstallSessionEvent
}

object ApkUpdateInstallEvents {
    private val _events = MutableSharedFlow<InstallSessionEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<InstallSessionEvent> = _events.asSharedFlow()

    fun emit(event: InstallSessionEvent) {
        _events.tryEmit(event)
    }
}

class UpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(
            PackageInstaller.EXTRA_STATUS,
            PackageInstaller.STATUS_FAILURE
        )
        val rawMessage = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)

        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirmIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_INTENT)
                }
                if (confirmIntent != null) {
                    ApkUpdateInstallEvents.emit(InstallSessionEvent.PendingUserAction(confirmIntent))
                } else {
                    ApkUpdateInstallEvents.emit(
                        InstallSessionEvent.Failure(
                            statusCode = PackageInstaller.STATUS_FAILURE,
                            rawMessage = rawMessage,
                            friendlyMessage = "Android could not open the package confirmation dialog."
                        )
                    )
                }
            }

            PackageInstaller.STATUS_SUCCESS -> {
                ApkUpdateInstallEvents.emit(InstallSessionEvent.Success)
            }

            else -> {
                ApkUpdateInstallEvents.emit(
                    InstallSessionEvent.Failure(
                        statusCode = status,
                        rawMessage = rawMessage,
                        friendlyMessage = ApkUpdateDiagnostics.mapPackageInstallerStatus(status, rawMessage)
                    )
                )
            }
        }
    }
}
