package com.example.abbreviations.data

/**
 * Satu kartu pada daftar: sebuah singkatan beserta seluruh definisinya
 * (satu singkatan bisa memiliki lebih dari satu arti di dokumen sumber).
 */
data class AbbrevEntry(
    val abbr: String,
    val defs: List<String>,
) {
    /** Kunci pencarian: huruf kecil, tanpa tanda baca/spasi ("A/C" -> "ac"). */
    val searchKey: String = abbr.lowercase().filter { it.isLetterOrDigit() }
}
