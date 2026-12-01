package br.com.erdelivery.app.core.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import br.com.erdelivery.app.core.ui.model.ClienteResumo
import br.com.erdelivery.app.core.ui.model.EntregaDisplay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PdfExporter(private val context: Context) {

    suspend fun exportarBackupTotal(
        entregas: List<EntregaDisplay>,
        nomeArquivo: String
    ): Result<String> = withContext(Dispatchers.IO) {
        if (entregas.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Nenhuma entrega para exportar"))
        }

        runCatching {
            val document = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                var page = document.startPage(pageInfo)
                var canvas = page.canvas
                val paint = Paint()
                var y = 40f

                paint.textSize = 20f
                paint.isFakeBoldText = true
                canvas.drawText("Backup Total de Entregas", 20f, y, paint)
                y += 40f

                val entregasPorCliente = entregas.groupBy { it.clienteNome }

                entregasPorCliente.forEach { (cliente, listaDeEntregas) ->
                    paint.textSize = 16f
                    paint.isFakeBoldText = true
                    y += 20f
                    canvas.drawText("Cliente: $cliente", 20f, y, paint)
                    y += 25f

                    paint.textSize = 12f
                    paint.isFakeBoldText = false

                    listaDeEntregas.forEach { entrega ->
                        if (y > 800) {
                            document.finishPage(page)
                            page = document.startPage(pageInfo)
                            canvas = page.canvas
                            y = 40f
                        }
                        val statusPago = if (entrega.pago) "Paga" else "Não Paga"
                        val statusRealizada = if (entrega.realizada) "Realizada" else "Não Realizada"
                        val text = "${entrega.data} - ${entrega.cidade} - ${entrega.bairroNome} - R$ ${String.format("%.2f", entrega.valor)} ($statusPago, $statusRealizada)"
                        canvas.drawText(text, 30f, y, paint)
                        y += 20f
                    }
                }

                document.finishPage(page)
                savePdf(document, nomeArquivo)
            } finally {
                document.close()
            }
            "PDF salvo em Downloads!"
        }
    }

    suspend fun exportarResumoCliente(
        clienteNome: String,
        resumo: ClienteResumo,
        entregas: List<EntregaDisplay>,
        nomeArquivo: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val document = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                var page = document.startPage(pageInfo)
                var canvas = page.canvas
                val paint = Paint()
                var y = 40f

                paint.textSize = 20f
                paint.isFakeBoldText = true
                canvas.drawText("Resumo de Cobrança", 20f, y, paint)
                y += 40f

                paint.textSize = 16f
                paint.isFakeBoldText = false
                canvas.drawText("Cliente: $clienteNome", 20f, y, paint)
                y += 40f

                paint.textSize = 14f
                canvas.drawText("Total de entregas realizadas: ${resumo.totalEntregasRealizadas}", 20f, y, paint)
                y += 25f

                canvas.drawText("Total de entregas pagas: ${resumo.totalEntregasPagas}", 20f, y, paint)
                y += 25f
                canvas.drawText("Valor total pago: R$ ${String.format("%.2f", resumo.valorTotalPago)}", 20f, y, paint)
                y += 40f

                paint.isFakeBoldText = true
                canvas.drawText("Total de entregas não pagas: ${resumo.totalEntregasNaoPagas}", 20f, y, paint)
                y += 25f
                canvas.drawText("Valor total a pagar: R$ ${String.format("%.2f", resumo.valorTotalNaoPago)}", 20f, y, paint)
                y += 40f

                paint.textSize = 12f
                paint.isFakeBoldText = false
                entregas.forEach { entrega ->
                    if (y > 800) {
                        document.finishPage(page)
                        page = document.startPage(pageInfo)
                        canvas = page.canvas
                        y = 40f
                    }
                    val statusPago = if (entrega.pago) "Paga" else "Não Paga"
                    val text = "${entrega.data} - ${entrega.cidade} - ${entrega.bairroNome} - R$ ${String.format("%.2f", entrega.valor)} ($statusPago)"
                    canvas.drawText(text, 30f, y, paint)
                    y += 20f
                }

                document.finishPage(page)
                savePdf(document, nomeArquivo)
            } finally {
                document.close()
            }
            "PDF salvo em Downloads!"
        }
    }

    suspend fun exportarNaoPagasCliente(
        clienteNome: String,
        entregas: List<EntregaDisplay>,
        nomeArquivo: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val document = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                var page = document.startPage(pageInfo)
                var canvas = page.canvas
                val paint = Paint()
                var y = 40f

                paint.textSize = 20f
                paint.isFakeBoldText = true
                canvas.drawText("Relatório de Cobrança", 20f, y, paint)
                y += 40f

                paint.textSize = 16f
                paint.isFakeBoldText = false
                canvas.drawText("Cliente: $clienteNome", 20f, y, paint)
                y += 40f

                val sdfInput = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val sdfOutput = SimpleDateFormat("EEEE", Locale("pt", "BR"))

                val entregasAgrupadasPorDia = entregas.groupBy { display ->
                    try {
                        val date = sdfInput.parse(display.data)
                        sdfOutput.format(date!!).replaceFirstChar { it.uppercase() }
                    } catch (_: Exception) {
                        "Data Indefinida"
                    }
                }

                entregasAgrupadasPorDia.forEach { (diaSemana, listaEntregas) ->
                    if (y > 750) {
                        document.finishPage(page)
                        page = document.startPage(pageInfo)
                        canvas = page.canvas
                        y = 40f
                    }

                    paint.textSize = 14f
                    paint.isFakeBoldText = true
                    y += 10f
                    canvas.drawText(diaSemana, 20f, y, paint)
                    y += 20f

                    paint.textSize = 12f
                    paint.isFakeBoldText = false

                    listaEntregas.forEach { entrega ->
                        if (y > 800) {
                            document.finishPage(page)
                            page = document.startPage(pageInfo)
                            canvas = page.canvas
                            y = 40f
                        }
                        val text = "${entrega.data} - ${entrega.cidade} - ${entrega.bairroNome} - R$ ${String.format("%.2f", entrega.valor)}"
                        canvas.drawText(text, 35f, y, paint)
                        y += 20f
                    }
                    y += 10f
                }

                val total = entregas.sumOf { it.valor }
                paint.textSize = 14f
                paint.isFakeBoldText = true
                y += 20f
                if (y > 800) {
                    document.finishPage(page)
                    page = document.startPage(pageInfo)
                    canvas = page.canvas
                    y = 40f
                }
                canvas.drawText("Total a pagar: R$ ${String.format("%.2f", total)}", 20f, y, paint)

                document.finishPage(page)
                savePdf(document, nomeArquivo)
            } finally {
                document.close()
            }
            "PDF salvo em Downloads!"
        }
    }

    private fun savePdf(document: PdfDocument, nomeArquivo: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "$nomeArquivo.pdf")
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                ?: error("Não foi possível criar arquivo PDF.")
            resolver.openOutputStream(uri)?.use { document.writeTo(it) }
                ?: error("Não foi possível abrir fluxo de escrita do PDF.")
        } else {
            @Suppress("DEPRECATION")
            val file = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "$nomeArquivo.pdf"
            )
            FileOutputStream(file).use { document.writeTo(it) }
        }
    }

    companion object {
        fun buildUniqueFileName(prefix: String, clienteNome: String, date: Date = Date()): String {
            val normalized = java.text.Normalizer.normalize(clienteNome.trim(), java.text.Normalizer.Form.NFD)
                .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
                .replace(Regex("[^A-Za-z0-9_-]+"), "_")
                .trim('_')
                .ifEmpty { "Cliente" }
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(date)
            return "${prefix}_${normalized}_$timestamp"
        }
    }
}
