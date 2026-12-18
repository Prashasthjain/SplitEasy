package com.example.spliteasy.domain.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object UpiHelper {

    fun buildUpiUri(
        payeeUpiId: String,
        payeeName: String,
        amount: Double,
        note: String = "SplitEasy Settlement"
    ): Uri {
        val formattedAmount = String.format("%.2f", amount)
        val uriString = "upi://pay" +
                "?pa=${Uri.encode(payeeUpiId)}" +
                "&pn=${Uri.encode(payeeName)}" +
                "&am=${Uri.encode(formattedAmount)}" +
                "&cu=INR" +
                "&tn=${Uri.encode(note)}"
        return Uri.parse(uriString)
    }

    fun launchUpiPayment(
        context: Context,
        payeeUpiId: String,
        payeeName: String,
        amount: Double,
        note: String = "SplitEasy Settlement"
    ) {
        if (payeeUpiId.isBlank()) {
            Toast.makeText(context, "UPI ID is not set for $payeeName", Toast.LENGTH_SHORT).show()
            return
        }

        val uri = buildUpiUri(payeeUpiId, payeeName, amount, note)
        val intent = Intent(Intent.ACTION_VIEW, uri)

        val chooser = Intent.createChooser(intent, "Pay ₹${String.format("%.2f", amount)} to $payeeName via UPI")
        try {
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "No UPI Payment App found on device", Toast.LENGTH_SHORT).show()
        }
    }
}
