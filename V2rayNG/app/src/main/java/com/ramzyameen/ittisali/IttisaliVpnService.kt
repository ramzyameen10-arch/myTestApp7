package com.ramzyameen.ittisali

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor

class IttisaliVpnService : VpnService() {
    private var vpnInterface: ParcelFileDescriptor? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopVpn()
                stopSelf()
                return START_NOT_STICKY
            }
            else -> startVpn()
        }
        return START_STICKY
    }

    private fun startVpn() {
        if (vpnInterface != null) return
        val builder = Builder()
            .setSession("اتصالي")
            .addAddress("10.66.0.2", 32)
            .addRoute("0.0.0.0", 0)
            .setMtu(1400)
        vpnInterface = builder.establish()
    }

    private fun stopVpn() {
        vpnInterface?.close()
        vpnInterface = null
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.ramzyameen.ittisali.START"
        const val ACTION_STOP = "com.ramzyameen.ittisali.STOP"
    }
}
