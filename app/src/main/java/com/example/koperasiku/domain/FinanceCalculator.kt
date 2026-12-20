package com.example.koperasiku.domain

import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToLong

object FinanceCalculator {
    val JAKARTA_ZONE: ZoneId = ZoneId.of("Asia/Jakarta")
    private val ID_LOCALE = Locale("id", "ID")
    private val DISPLAY_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy", ID_LOCALE)
    private val ISO_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE

    fun formatRupiah(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(ID_LOCALE).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        val cleaned = formatter.format(amount.roundToLong())
            .replace("\u00A0", "")
            .replace("Rp ", "Rp")
        return if (cleaned.startsWith("Rp")) cleaned else "Rp$cleaned"
    }

    fun formatTanggal(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "-"
        return runCatching {
            val datePart = isoDate.take(10)
            LocalDate.parse(datePart, ISO_DATE_FORMATTER).format(DISPLAY_DATE_FORMATTER)
        }.getOrDefault(isoDate)
    }

    fun todayIsoJakarta(): String = LocalDate.now(JAKARTA_ZONE).format(ISO_DATE_FORMATTER)

    fun calculatePlafon(totalSaldoSimpanan: Double, multiplier: Double = 3.0): Double {
        return totalSaldoSimpanan.coerceAtLeast(0.0) * multiplier
    }

    data class InstallmentScheduleItem(
        val angsuranKe: Int,
        val jatuhTempo: String,
        val jumlahPokok: Double,
        val jumlahBunga: Double,
        val totalTagihan: Double
    )

    data class LoanSimulationResult(
        val totalBunga: Double,
        val totalTagihan: Double,
        val jadwal: List<InstallmentScheduleItem>
    )

    fun simulateFlatLoan(
        jumlahPinjaman: Double,
        tenorBulan: Int,
        bungaPersenPerBulan: Double,
        startDate: LocalDate = LocalDate.now(JAKARTA_ZONE)
    ): LoanSimulationResult {
        require(jumlahPinjaman > 0) { "Jumlah pinjaman harus lebih dari 0" }
        require(tenorBulan in 1..36) { "Tenor harus antara 1 sampai 36 bulan" }
        require(bungaPersenPerBulan >= 0.0) { "Bunga tidak boleh negatif" }

        val pokokPerBulanRaw = jumlahPinjaman / tenorBulan
        val bungaPerBulanRaw = jumlahPinjaman * (bungaPersenPerBulan / 100.0)
        val totalBunga = (bungaPerBulanRaw * tenorBulan).roundToLong().toDouble()
        val totalTagihan = (jumlahPinjaman + totalBunga).roundToLong().toDouble()

        val pokokBulat = pokokPerBulanRaw.roundToLong().toDouble()
        val bungaBulat = bungaPerBulanRaw.roundToLong().toDouble()

        var accumulatedPokok = 0.0
        var accumulatedBunga = 0.0

        val items = (1..tenorBulan).map { idx ->
            val dueDate = startDate.plusMonths(idx.toLong()).format(ISO_DATE_FORMATTER)
            if (idx < tenorBulan) {
                accumulatedPokok += pokokBulat
                accumulatedBunga += bungaBulat
                InstallmentScheduleItem(
                    angsuranKe = idx,
                    jatuhTempo = dueDate,
                    jumlahPokok = pokokBulat,
                    jumlahBunga = bungaBulat,
                    totalTagihan = pokokBulat + bungaBulat
                )
            } else {
                val sisaPokok = (jumlahPinjaman - accumulatedPokok).coerceAtLeast(0.0)
                val sisaBunga = (totalBunga - accumulatedBunga).coerceAtLeast(0.0)
                InstallmentScheduleItem(
                    angsuranKe = idx,
                    jatuhTempo = dueDate,
                    jumlahPokok = sisaPokok,
                    jumlahBunga = sisaBunga,
                    totalTagihan = sisaPokok + sisaBunga
                )
            }
        }

        return LoanSimulationResult(
            totalBunga = totalBunga,
            totalTagihan = totalTagihan,
            jadwal = items
        )
    }

    fun isInstallmentOverdue(
        jatuhTempoIso: String,
        status: String,
        today: LocalDate = LocalDate.now(JAKARTA_ZONE)
    ): Boolean {
        if (status == "lunas") return false
        return runCatching {
            val due = LocalDate.parse(jatuhTempoIso.take(10), ISO_DATE_FORMATTER)
            today.isAfter(due)
        }.getOrDefault(false)
    }
}