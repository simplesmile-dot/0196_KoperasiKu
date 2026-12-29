package com.example.koperasiku

import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.domain.InputValidators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExampleUnitTest {
    @Test
    fun calculatePlafon_defaultMultiplier3x() {
        assertEquals(3_000_000.0, FinanceCalculator.calculatePlafon(1_000_000.0), 0.001)
        assertEquals(0.0, FinanceCalculator.calculatePlafon(-50_000.0), 0.001)
    }

    @Test
    fun simulateFlatLoan_roundingAbsorbedByLastInstallment() {
        val result = FinanceCalculator.simulateFlatLoan(
            jumlahPinjaman = 1_000_000.0,
            tenorBulan = 3,
            bungaPersenPerBulan = 1.0,
            startDate = LocalDate.of(2026, 1, 1)
        )
        assertEquals(3, result.jadwal.size)
        assertEquals(30_000.0, result.totalBunga, 0.001)
        assertEquals(1_030_000.0, result.totalTagihan, 0.001)
        assertEquals(1_000_000.0, result.jadwal.sumOf { it.jumlahPokok }, 0.001)
        assertEquals(30_000.0, result.jadwal.sumOf { it.jumlahBunga }, 0.001)
        assertEquals("2026-02-01", result.jadwal[0].jatuhTempo)
        assertEquals("2026-04-01", result.jadwal[2].jatuhTempo)
    }

    @Test
    fun isInstallmentOverdue_respectsStatusAndDate() {
        val today = LocalDate.of(2026, 5, 10)
        assertTrue(FinanceCalculator.isInstallmentOverdue("2026-05-09", "belum_bayar", today))
        assertFalse(FinanceCalculator.isInstallmentOverdue("2026-05-10", "belum_bayar", today))
        assertFalse(FinanceCalculator.isInstallmentOverdue("2026-05-01", "lunas", today))
    }

    @Test
    fun formatRupiah_usesIndonesianFormat() {
        assertEquals("Rp1.500.000", FinanceCalculator.formatRupiah(1_500_000.0))
    }

    @Test
    fun inputValidators_validateFieldsCorrectly() {
        assertNull(InputValidators.validateName("Ahmad Zidane"))
        assertNotNull(InputValidators.validateName("Ahmad123"))

        assertNull(InputValidators.validateNik("1234567890123456"))
        assertNotNull(InputValidators.validateNik("12345"))

        assertNull(InputValidators.validateEmail("user@koperasi.id"))
        assertNotNull(InputValidators.validateEmail("bukan-email"))

        assertNull(InputValidators.validatePhone("081234567890"))
        assertNotNull(InputValidators.validatePhone("0812"))
        assertNotNull(InputValidators.validatePhone("081234567890123456"))

        assertNull(InputValidators.validatePassword("rahasia8"))
        assertNotNull(InputValidators.validatePassword("1234567"))
    }
}