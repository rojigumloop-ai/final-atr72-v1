package com.example

import com.example.model.AtrBookletCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun catalog_coversAll185PagesContinuously() {
    for (page in 1..185) {
      val chapter = AtrBookletCatalog.findChapterForPage(page)
      assertTrue(
        "Page $page should be within ${chapter.code} (${chapter.startPage}..${chapter.endPage})",
        page in chapter.startPage..chapter.endPage,
      )
    }
  }

  @Test
  fun catalog_mapsKeyAtaChaptersAccurately() {
    assertEquals("ATA 21", AtrBookletCatalog.findChapterForPage(3).code)
    assertEquals("ATA 24", AtrBookletCatalog.findChapterForPage(22).code)
    assertEquals("ATA 32", AtrBookletCatalog.findChapterForPage(86).code)
    assertEquals("ATA 70", AtrBookletCatalog.findChapterForPage(141).code)
    assertEquals("ANNEXES", AtrBookletCatalog.findChapterForPage(157).code)
    assertEquals("TECH PUB", AtrBookletCatalog.findChapterForPage(177).code)
    assertEquals("ANNEX 2", AtrBookletCatalog.findChapterForPage(182).code)
  }
}
