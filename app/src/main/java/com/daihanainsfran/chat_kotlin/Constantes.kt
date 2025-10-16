package com.daihanainsfran.chat_kotlin

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
object Constantes {
    fun obtenerTiempoD() : Long {
        return System.currentTimeMillis()
    }

    fun formatoFecha(tiempo: Long): String {
        val calendar = Calendar.getInstance(Locale.ENGLISH)
        calendar.timeInMillis = tiempo

        return SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH).format(calendar.time)
    }


}