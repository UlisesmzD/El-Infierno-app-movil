package com.ebc.el_infierno

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

private const val CANAL_PEDIDOS = "pedidos"

@Composable
fun NotificacionAlRecibirPedido(numeroPedido: Int) {
    val context = LocalContext.current
    var gestionada by rememberSaveable(numeroPedido) { mutableStateOf(false) }
    val permiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { permitido ->
        if (permitido) publicarPedidoEnPreparacion(context, numeroPedido)
    }

    LaunchedEffect(numeroPedido) {
        if (!gestionada) {
            gestionada = true
            crearCanalPedidos(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                permiso.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                publicarPedidoEnPreparacion(context, numeroPedido)
            }
        }
    }
}

private fun crearCanalPedidos(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val canal = NotificationChannel(
            CANAL_PEDIDOS,
            "Estado de pedidos",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisos sobre la preparación de tus pedidos"
        }
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(canal)
    }
}

@SuppressLint("MissingPermission")
private fun publicarPedidoEnPreparacion(context: Context, numeroPedido: Int) {
    if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) return

    val abrirApp = PendingIntent.getActivity(
        context,
        numeroPedido,
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notificacion = NotificationCompat.Builder(context, CANAL_PEDIDOS)
        .setSmallIcon(R.drawable.ic_notificacion_pedido)
        .setContentTitle("El Infierno")
        .setContentText("Tu pedido #$numeroPedido está en preparación.")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(abrirApp)
        .setAutoCancel(true)
        .build()
    NotificationManagerCompat.from(context).notify(numeroPedido, notificacion)
}
