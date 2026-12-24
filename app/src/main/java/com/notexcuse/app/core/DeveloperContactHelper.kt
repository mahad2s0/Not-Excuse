package com.notexcuse.app.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object DeveloperContactHelper {
    fun openWhatsAppSupport(context: Context) {
        val uri = Uri.parse(Constants.DEVELOPER_WHATSAPP_URL)
        val whatsAppIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val businessIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.whatsapp.w4b")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val pm = context.packageManager
        val chosen = when {
            whatsAppIntent.resolveActivity(pm) != null -> whatsAppIntent
            businessIntent.resolveActivity(pm) != null -> businessIntent
            fallbackIntent.resolveActivity(pm) != null -> fallbackIntent
            else -> null
        }

        if (chosen != null) {
            runCatching { context.startActivity(chosen) }
                .onFailure {
                    Toast.makeText(
                        context,
                        "WhatsApp: ${Constants.DEVELOPER_WHATSAPP_NUMBER}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        } else {
            Toast.makeText(
                context,
                "No app available to open WhatsApp (${Constants.DEVELOPER_WHATSAPP_NUMBER}).",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
