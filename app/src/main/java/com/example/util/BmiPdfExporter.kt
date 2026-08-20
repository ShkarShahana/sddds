package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.BmiEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BmiPdfExporter {
    fun exportToPdfAndShare(context: Context, history: List<BmiEntity>) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 24f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val textPaint = Paint().apply {
            textSize = 14f
            isAntiAlias = true
        }

        var currentY = 50f
        val startX = 50f

        canvas.drawText("BMI Calculator History Report", startX, currentY, titlePaint)
        currentY += 40f

        val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

        for (item in history) {
            val dateStr = dateFormat.format(Date(item.timestamp))
            val gender = if (item.isMale) "Male" else "Female"
            val unitStr = if (item.isMetric) "kg/cm" else "lbs/in"
            
            canvas.drawText("Date: $dateStr", startX, currentY, textPaint)
            currentY += 20f
            canvas.drawText("BMI: ${String.format("%.1f", item.bmi)} | $gender | Age: ${item.age}", startX, currentY, textPaint)
            currentY += 20f
            canvas.drawText("Weight: ${String.format("%.1f", item.weight)} | Height: ${String.format("%.1f", item.height)} ($unitStr)", startX, currentY, textPaint)
            currentY += 20f
            if (item.bmr > 0) {
                canvas.drawText("BMR: ${String.format("%.1f", item.bmr)} kcal | TDEE: ${String.format("%.1f", item.tdee)} kcal", startX, currentY, textPaint)
                currentY += 20f
            }
            
            currentY += 10f
            canvas.drawLine(startX, currentY, 545f, currentY, textPaint)
            currentY += 30f

            if (currentY > 800f) {
                // Break page if it gets too long, simplified for now
                break
            }
        }

        document.finishPage(page)

        val dir = File(context.cacheDir, "pdfs")
        if (!dir.exists()) dir.mkdirs()
        
        val file = File(dir, "bmi_history.pdf")
        
        try {
            document.writeTo(FileOutputStream(file))
        } catch (e: Exception) {
            e.printStackTrace()
        }
        document.close()

        sharePdf(context, file)
    }

    private fun sharePdf(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share BMI History PDF"))
    }
}
