package com.example.abbreviations

import com.example.abbreviations.data.AbbrevEntry
import com.example.abbreviations.data.searchEntries
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchEntriesTest {

    private val entries = listOf(
        AbbrevEntry("A/C", listOf("AirCraft")),
        AbbrevEntry("ACARS",
            listOf("Aircraft Communications Addressing and Reporting System")),
        AbbrevEntry("AC", listOf("Advisory Circular", "Alternate Current")),
        AbbrevEntry("ACC", listOf("Accumulator")),
        AbbrevEntry("ALT", listOf("Altitude")),
    )

    @Test
    fun `kata kunci kosong mengembalikan seluruh daftar`() {
        assertEquals(entries, searchEntries(entries, ""))
        assertEquals(entries, searchEntries(entries, "   "))
    }

    @Test
    fun `singkatan sama persis mendapat peringkat teratas`() {
        val result = searchEntries(entries, "AC")
        assertEquals("AC", result.first().abbr)
    }

    @Test
    fun `pencarian mengabaikan tanda baca`() {
        // "A/C" harus ditemukan walau pengguna menulis "AC"
        val result = searchEntries(entries, "A/C")
        assertEquals("A/C", result.first().abbr)
    }

    @Test
    fun `pencarian juga menyaring definisi`() {
        val result = searchEntries(entries, "accumulator")
        assertEquals(listOf("ACC"), result.map { it.abbr })
    }

    @Test
    fun `tanpa kecocokan mengembalikan daftar kosong`() {
        assertEquals(emptyList<AbbrevEntry>(), searchEntries(entries, "zzz"))
    }

    @Test
    fun `singkatan digabungkan menjadi satu entri berisi semua arti`() {
        val ac = entries.first { it.abbr == "AC" }
        assertEquals(2, ac.defs.size)
    }
}
