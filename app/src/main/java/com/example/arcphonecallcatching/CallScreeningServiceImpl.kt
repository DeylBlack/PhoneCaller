package com.example.arcphonecallcatching

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat

@RequiresApi(Build.VERSION_CODES.Q)
class CallScreeningServiceImpl : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        Log.e("CALL_POC", "onScreenCall CALLED")

        val phoneNumber = callDetails.handle?.schemeSpecificPart
        val direction = callDetails.callDirection

        Log.d("CALL_POC", "onScreenCall triggered, number: $phoneNumber, direction: $direction")

        // Обновляем Flow
        IncomingCallNotifier.notifyNumber(phoneNumber)

        // Показываем Notification (надежнее чем Toast)
        if (phoneNumber != null) {
            showNotification(phoneNumber)
        }

        respondToCall(
            callDetails,
            CallResponse.Builder()
                .setDisallowCall(false)
                .setSkipCallLog(false)
                .setSkipNotification(false)
                .build()
        )
    }

    override fun onCreate() {
        super.onCreate()
        Log.e("CALL_POC", "CallScreeningService onCreate")
    }

    override fun onBind(intent: Intent?): IBinder? {
        Log.e("CALL_POC", "CallScreeningService onBind")
        return super.onBind(intent)
    }

    private fun showNotification(number: String) {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "incoming_calls"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Incoming Calls",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Входящий звонок")
            .setContentText(number)
            .setSmallIcon(android.R.drawable.sym_call_incoming)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}