package com.example.barberiajacobmanager.ui.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.barberiajacobmanager.data.*
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Exporter {

    fun exportToCSV(
        context: Context,
        ventas: List<Venta>,
        clientes: List<Cliente>,
        stock: List<Stock>
    ): File? {
        try {
            val dir = context.getExternalFilesDir(null) ?: context.filesDir
            val file = File(dir, "reporte_barberia_${System.currentTimeMillis()}.csv")
            val writer = file.printWriter()

            // VENTAS SECTION
            writer.println("=== VENTAS ===")
            writer.println("ID;Fecha;Cliente;Servicio;Precio;Metodo Pago;Estado;Duracion (Min)")
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            ventas.forEach { v ->
                val fechaStr = sdf.format(Date(v.fecha))
                val estado = if (v.estaPendiente) "PENDIENTE" else "PAGADO"
                val duracionMin = (v.duracionSegundos ?: 0L) / 60
                writer.println("${v.id};$fechaStr;${v.clienteNombre};${v.servicioNombre};${v.precio};${v.metodoPago ?: ""};$estado;$duracionMin")
            }

            writer.println()

            // CLIENTES SECTION
            writer.println("=== CLIENTES ===")
            writer.println("ID;Nombre;Telefono;Observaciones;Ultima Visita")
            clientes.forEach { c ->
                val ultimaStr = c.fechaUltimaVisita?.let { sdf.format(Date(it)) } ?: "Nunca"
                writer.println("${c.id};${c.nombre};${c.telefono ?: ""};${c.observaciones ?: ""};$ultimaStr")
            }

            writer.println()

            // STOCK SECTION
            writer.println("=== STOCK E INVENTARIO ===")
            writer.println("ID;Producto;Stock Actual;Stock Minimo;Estado")
            stock.forEach { s ->
                val estado = if (s.stockActual <= s.stockMinimo) "REPOSICION REQUERIDA" else "OK"
                writer.println("${s.id};${s.nombre};${s.stockActual};${s.stockMinimo};$estado")
            }

            writer.flush()
            writer.close()
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun exportToPDF(
        context: Context,
        ventas: List<Venta>,
        filtro: String // "Hoy", "Semana", "Mes", "Año"
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size: 595 x 842
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        val paint = Paint()
        val titlePaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 20f
            color = Color.BLACK
        }
        val headerPaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 12f
            color = Color.WHITE
        }
        val textPaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textSize = 10f
            color = Color.BLACK
        }
        val boldTextPaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 10f
            color = Color.BLACK
        }
        val accentPaint = Paint().apply {
            color = Color.parseColor("#D32F2F") // Barber Red color
        }

        var y = 40f

        // Draw header background
        canvas.drawRect(30f, y, 565f, y + 60f, accentPaint)
        
        // Header Text
        titlePaint.color = Color.WHITE
        canvas.drawText("BARBERIA JACOB MANAGER", 45f, y + 38f, titlePaint)
        
        val dateSdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        textPaint.color = Color.WHITE
        canvas.drawText("Reporte de Ingresos - Periodo: $filtro | Generado: ${dateSdf.format(Date())}", 45f, y + 54f, textPaint)
        
        y += 85f

        // Draw Summary Box
        paint.color = Color.parseColor("#F5F5F5")
        canvas.drawRect(30f, y, 565f, y + 70f, paint)
        
        boldTextPaint.color = Color.BLACK
        textPaint.color = Color.BLACK
        canvas.drawText("RESUMEN DE INGRESOS", 40f, y + 20f, boldTextPaint)
        
        val totalRecaudado = ventas.filter { !it.estaPendiente }.sumOf { it.precio }
        val totalPendiente = ventas.filter { it.estaPendiente }.sumOf { it.precio }
        val totalCortes = ventas.size

        canvas.drawText("Cortes Realizados: $totalCortes", 40f, y + 40f, textPaint)
        canvas.drawText("Total Cobrado: $${String.format(Locale.US, "%,.2f", totalRecaudado)}", 200f, y + 40f, textPaint)
        canvas.drawText("Total Pendiente: $${String.format(Locale.US, "%,.2f", totalPendiente)}", 380f, y + 40f, textPaint)
        
        y += 90f

        // Table Header
        paint.color = Color.parseColor("#121212")
        canvas.drawRect(30f, y, 565f, y + 20f, paint)
        
        canvas.drawText("Fecha", 35f, y + 14f, headerPaint)
        canvas.drawText("Cliente", 130f, y + 14f, headerPaint)
        canvas.drawText("Servicio", 260f, y + 14f, headerPaint)
        canvas.drawText("Precio", 390f, y + 14f, headerPaint)
        canvas.drawText("Pago", 460f, y + 14f, headerPaint)
        canvas.drawText("Estado", 515f, y + 14f, headerPaint)

        y += 20f

        val itemSdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        var count = 0

        ventas.forEach { v ->
            if (y > 780f) {
                // End current page and start a new one
                pdfDocument.finishPage(page)
                pageInfo.let {
                    page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(595, 842, count + 2).create())
                    canvas = page.canvas
                    y = 40f
                }
                
                // Redraw table header on new page
                paint.color = Color.parseColor("#121212")
                canvas.drawRect(30f, y, 565f, y + 20f, paint)
                canvas.drawText("Fecha", 35f, y + 14f, headerPaint)
                canvas.drawText("Cliente", 130f, y + 14f, headerPaint)
                canvas.drawText("Servicio", 260f, y + 14f, headerPaint)
                canvas.drawText("Precio", 390f, y + 14f, headerPaint)
                canvas.drawText("Pago", 460f, y + 14f, headerPaint)
                canvas.drawText("Estado", 515f, y + 14f, headerPaint)
                y += 20f
                count++
            }

            // Zebra striping
            paint.color = if (count % 2 == 0) Color.WHITE else Color.parseColor("#FAFAFA")
            canvas.drawRect(30f, y, 565f, y + 18f, paint)

            canvas.drawText(itemSdf.format(Date(v.fecha)), 35f, y + 13f, textPaint)
            
            // Truncate client name if too long
            val cliName = if (v.clienteNombre.length > 20) v.clienteNombre.substring(0, 18) + ".." else v.clienteNombre
            canvas.drawText(cliName, 130f, y + 13f, textPaint)
            
            // Truncate service name if too long
            val servName = if (v.servicioNombre.length > 20) v.servicioNombre.substring(0, 18) + ".." else v.servicioNombre
            canvas.drawText(servName, 260f, y + 13f, textPaint)
            
            canvas.drawText("$${String.format(Locale.US, "%,.0f", v.precio)}", 390f, y + 13f, textPaint)
            canvas.drawText(v.metodoPago ?: "-", 460f, y + 13f, textPaint)

            // Red color for pending
            val statusPaint = Paint(textPaint)
            if (v.estaPendiente) {
                statusPaint.color = Color.parseColor("#D32F2F")
                canvas.drawText("PENDIENTE", 515f, y + 13f, statusPaint)
            } else {
                statusPaint.color = Color.parseColor("#2E7D32")
                canvas.drawText("PAGADO", 515f, y + 13f, statusPaint)
            }

            y += 18f
            count++
        }

        // Draw footer
        pdfDocument.finishPage(page)

        try {
            val dir = context.getExternalFilesDir(null) ?: context.filesDir
            val file = File(dir, "reporte_barberia_${filtro.lowercase()}_${System.currentTimeMillis()}.pdf")
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            outputStream.flush()
            outputStream.close()
            pdfDocument.close()
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            return null
        }
    }

    fun exportBackup(
        context: Context,
        ventas: List<Venta>,
        clientes: List<Cliente>,
        servicios: List<Servicio>,
        stock: List<Stock>,
        movimientos: List<MovimientoStock>,
        metas: List<Meta>,
        tiempos: List<RegistroTiempo>
    ): File? {
        try {
            val dir = context.getExternalFilesDir(null) ?: context.filesDir
            val file = File(dir, "respaldo_barberia_jacob_${System.currentTimeMillis()}.json")
            val writer = file.printWriter()

            val json = StringBuilder()
            json.append("{\n")
            
            // Clientes
            json.append("  \"clientes\": [\n")
            clientes.forEachIndexed { i, c ->
                json.append("    {\"id\":${c.id}, \"nombre\":\"${escapeJson(c.nombre)}\", \"telefono\":${c.telefono?.let { "\"$it\"" } ?: "null"}, \"observaciones\":${c.observaciones?.let { "\"${escapeJson(it)}\"" } ?: "null"}, \"fechaUltimaVisita\":${c.fechaUltimaVisita ?: "null"}}")
                if (i < clientes.size - 1) json.append(",")
                json.append("\n")
            }
            json.append("  ],\n")

            // Servicios
            json.append("  \"servicios\": [\n")
            servicios.forEachIndexed { i, s ->
                json.append("    {\"id\":${s.id}, \"nombre\":\"${escapeJson(s.nombre)}\", \"precio\":${s.precio}, \"duracionEstimadaMinutos\":${s.duracionEstimadaMinutos}}")
                if (i < servicios.size - 1) json.append(",")
                json.append("\n")
            }
            json.append("  ],\n")

            // Ventas
            json.append("  \"ventas\": [\n")
            ventas.forEachIndexed { i, v ->
                json.append("    {\"id\":${v.id}, \"clienteId\":${v.clienteId}, \"clienteNombre\":\"${escapeJson(v.clienteNombre)}\", \"servicioId\":${v.servicioId}, \"servicioNombre\":\"${escapeJson(v.servicioNombre)}\", \"fecha\":${v.fecha}, \"precio\":${v.precio}, \"metodoPago\":${v.metodoPago?.let { "\"$it\"" } ?: "null"}, \"estaPendiente\":${v.estaPendiente}, \"duracionSegundos\":${v.duracionSegundos ?: "null"}}")
                if (i < ventas.size - 1) json.append(",")
                json.append("\n")
            }
            json.append("  ],\n")

            // Stock
            json.append("  \"stock\": [\n")
            stock.forEachIndexed { i, s ->
                json.append("    {\"id\":${s.id}, \"nombre\":\"${escapeJson(s.nombre)}\", \"stockActual\":${s.stockActual}, \"stockMinimo\":${s.stockMinimo}}")
                if (i < stock.size - 1) json.append(",")
                json.append("\n")
            }
            json.append("  ],\n")

            // Movimientos
            json.append("  \"movimientos\": [\n")
            movimientos.forEachIndexed { i, m ->
                json.append("    {\"id\":${m.id}, \"productoId\":${m.productoId}, \"productoNombre\":\"${escapeJson(m.productoNombre)}\", \"cantidad\":${m.cantidad}, \"tipo\":\"${m.tipo}\", \"fecha\":${m.fecha}}")
                if (i < movimientos.size - 1) json.append(",")
                json.append("\n")
            }
            json.append("  ],\n")

            // Metas
            json.append("  \"metas\": [\n")
            metas.forEachIndexed { i, m ->
                json.append("    {\"id\":${m.id}, \"descripcion\":\"${escapeJson(m.descripcion)}\", \"tipo\":\"${m.tipo}\", \"valorObjetivo\":${m.valorObjetivo}, \"valorActual\":${m.valorActual}, \"fechaInicio\":${m.fechaInicio}, \"fechaFin\":${m.fechaFin}}")
                if (i < metas.size - 1) json.append(",")
                json.append("\n")
            }
            json.append("  ],\n")

            // Registros de Tiempo
            json.append("  \"registrosTiempo\": [\n")
            tiempos.forEachIndexed { i, t ->
                json.append("    {\"id\":${t.id}, \"clienteId\":${t.clienteId}, \"servicioId\":${t.servicioId}, \"fecha\":${t.fecha}, \"tiempoSegundos\":${t.tiempoSegundos}}")
                if (i < tiempos.size - 1) json.append(",")
                json.append("\n")
            }
            json.append("  ]\n")

            json.append("}")
            writer.println(json.toString())
            writer.flush()
            writer.close()
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun escapeJson(str: String): String {
        return str.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "")
    }
}
