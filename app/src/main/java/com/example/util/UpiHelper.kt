package com.example.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build

enum class UpiAppOption(val displayName: String, val packageName: String?) {
    PHONE_PE("PhonePe", "com.phonepe.app"),
    GOOGLE_PAY("Google Pay", "com.google.android.apps.nbu.paisa.user"),
    PAYTM("Paytm", "net.one97.paytm"),
    ANY_UPI("Any UPI App", null)
}

enum class UpiResultStatus {
    SUCCESS,
    FAILURE,
    CANCELLED,
    UNKNOWN
}

data class UpiPaymentResult(
    val status: UpiResultStatus,
    val transactionId: String? = null
)

object UpiHelper {
    fun buildUpiDeepLink(
        upiId: String,
        payeeName: String,
        amount: Int,
        note: String,
        transactionRef: String? = null
    ): String {
        val builder = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", upiId)
            .appendQueryParameter("pn", payeeName)
            .appendQueryParameter("am", amount.toString())
            .appendQueryParameter("cu", "INR")
            .appendQueryParameter("tn", note)
        if (!transactionRef.isNullOrBlank()) {
            builder.appendQueryParameter("tr", transactionRef)
        }
        return builder.build().toString()
    }

    fun buildTableLink(tableLabel: String): String {
        return Uri.Builder()
            .scheme("srgo")
            .authority("menu")
            .appendQueryParameter("table", tableLabel.trim().ifEmpty { "Table 1" })
            .build()
            .toString()
    }

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun buildUpiPaymentIntent(
        context: Context,
        upiUri: String,
        preferredApp: UpiAppOption = UpiAppOption.ANY_UPI
    ): Intent? {
        val parsedUri = Uri.parse(upiUri)
        val targetPackage = preferredApp.packageName

        if (targetPackage != null && isPackageInstalled(context, targetPackage)) {
            val targeted = Intent(Intent.ACTION_VIEW, parsedUri).apply {
                setPackage(targetPackage)
            }
            if (targeted.resolveActivity(context.packageManager) != null) {
                return targeted
            }
        }

        val generic = Intent(Intent.ACTION_VIEW, parsedUri)
        val handlers = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.queryIntentActivities(
                generic,
                PackageManager.ResolveInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.queryIntentActivities(generic, 0)
        }

        return when {
            handlers.isEmpty() -> null
            handlers.size == 1 -> generic
            else -> Intent.createChooser(generic, "UPI ऐप चुनें (PhonePe / GPay / Paytm)")
        }
    }

    fun launchUpiApp(context: Context, upiUri: String): Boolean {
        val intent = buildUpiPaymentIntent(context, upiUri, UpiAppOption.ANY_UPI)
            ?: Intent(Intent.ACTION_VIEW, Uri.parse(upiUri))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun parseUpiResponse(data: Intent?): UpiPaymentResult {
        val raw = data?.getStringExtra("response")?.trim()
        if (raw.isNullOrEmpty()) {
            return UpiPaymentResult(status = UpiResultStatus.UNKNOWN)
        }

        var statusValue = ""
        var txnId: String? = null
        raw.split("&").forEach { part ->
            val pair = part.split("=", limit = 2)
            if (pair.size == 2) {
                val key = pair[0].trim().lowercase()
                val value = pair[1].trim()
                when (key) {
                    "status" -> statusValue = value.lowercase()
                    "txnid", "txnref", "approvalrefno" -> if (txnId.isNullOrBlank() && value.isNotBlank()) {
                        txnId = value
                    }
                }
            }
        }

        val parsedStatus = when (statusValue) {
            "success", "submitted" -> UpiResultStatus.SUCCESS
            "failure", "failed" -> UpiResultStatus.FAILURE
            "cancelled", "canceled" -> UpiResultStatus.CANCELLED
            else -> UpiResultStatus.UNKNOWN
        }
        return UpiPaymentResult(status = parsedStatus, transactionId = txnId)
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareTableLink(context: Context, tableLabel: String, link: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "SRGO Table Menu - $tableLabel")
            putExtra(Intent.EXTRA_TEXT, "$tableLabel Menu: $link")
        }
        val chooser = Intent.createChooser(shareIntent, "टेबल लिंक शेयर करें")
        context.startActivity(chooser)
    }
}
