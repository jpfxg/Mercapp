package com.example.mercapp

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object PriceNotificationHelper {

    private const val CHANNEL_ID = "mercapp_precios_channel"
    private const val CHANNEL_NAME = "Alertas de precios"

    fun crearCanal(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifica cuando un producto favorito sube o baja de precio"
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    fun notificarCambioPrecio(
        context: Context,
        producto: Producto,
        precioAnterior: Double,
        precioNuevo: Double
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permiso = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            if (permiso != PackageManager.PERMISSION_GRANTED) return
        }

        crearCanal(context)

        val bajo = precioNuevo < precioAnterior
        val diferencia = kotlin.math.abs(precioNuevo - precioAnterior)
        val titulo = if (bajo) {
            "¡Bajó de precio en ${producto.tienda.nombre}!"
        } else {
            "Subió de precio en ${producto.tienda.nombre}"
        }
        val verbo = if (bajo) "Bajó" else "Subió"
        val texto = "${producto.nombre}: antes ${formatoPesos(precioAnterior)} → ahora ${formatoPesos(precioNuevo)} ($verbo ${formatoPesos(diferencia)})"

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            producto.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(producto.id.hashCode(), notification)
    }
}