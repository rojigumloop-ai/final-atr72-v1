package com.example.data

object CdlRepository {

  val generalSections: List<GeneralGuideSection> =
    listOf(
      GeneralGuideSection(
        code = "1.01",
        title = "General",
        effectiveDate = "04 AUG 2023",
        points =
          listOf(
            "Dispatch of the aircraft with some secondary airframe missing parts is possible as indicated in this Configuration Deviation List (CDL). Any part not included in this list must be considered as necessary.",
            "Repairs or replacements must be done at the earliest opportunity. If not carried out, additional malfunctions could be triggered and may require taking the aircraft out of service.",
            "NI (Number Installed): Jumlah komponen terpasang standar. Tanda \"-\" menunjukkan jumlah bervariasi.",
            "NR (Number Required): Jumlah minimum komponen yang harus terpasang untuk dispatch CDL sesuai syarat yang tercantum.",
            "M (Maintenance): \"YES\" berarti prosedur perawatan di Maintenance Manual wajib dilakukan sebelum dispatch.",
            "PLACARD: \"YES\" berarti batasan tambahan dari kondisi dispatch wajib dipasang jelas sebagai placard di kokpit. \"NO\" berarti tidak perlu placard.",
          ),
      ),
      GeneralGuideSection(
        code = "2.01",
        title = "Limitations",
        effectiveDate = "07 MAR 2019",
        points =
          listOf(
            "Dispatch is prohibited with more than two (2) missing CDL items.",
            "No more than one (1) item per ATA chapter in this CDL may be missing unless specific dedicated combinations are indicated (Except static dischargers that are not to be accounted for in both limitations).",
            "When missing part introduces additional limitation, this limitation comes in addition to limitations of Flight Manual and must be clearly indicated by a placard.",
          ),
      ),
      GeneralGuideSection(
        code = "3.01",
        title = "Performances",
        effectiveDate = "07 MAR 2019",
        points =
          listOf(
            "Performance penalties, if any, are indicated in the dispatch conditions.",
            "Performance penalties are cumulative unless specific penalties for particular combinations of missing parts are indicated.",
            "These takeoff, en route, and landing penalties apply to the most limiting corresponding weight.",
          ),
      ),
    )

  val items: List<CdlItem> =
    listOf(
      // ATA 23 COMMUNICATIONS
      CdlItem(
        id = "23.01",
        chapter = AtaChapter.ATA_23,
        title = "Static Dischargers",
        approvalDate = "10 AUG 2025",
        effectivity = "ALL",
        ni = "25",
        nr = "17",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition = "Any in excess of 17 may be missing provided that:",
        conditions =
          listOf(
            "(a) Each aileron is equipped with at least 4 operative static dischargers, and",
            "(b) Rudder is equipped with at least 4 operative static dischargers, and",
            "(c) Each elevator is equipped with at least 2 operative static dischargers, and",
            "(d) Tail cone is equipped with at least 1 operative static discharger.",
          ),
        notes =
          listOf(
            "Dikecualikan dari batasan maks. 2 item CDL dan maks. 1 item per ATA chapter (Section 2.01)."
          ),
        operationalReminder =
          "Pastikan minimum per bidang kendali terpenuhi: Aileron ≥ 4/sisi, Rudder ≥ 4, Elevator ≥ 2/sisi, Tail cone ≥ 1.",
      ),
      // ATA 27 FLIGHT CONTROLS
      CdlItem(
        id = "27.01",
        chapter = AtaChapter.ATA_27,
        title = "Flap Hinge Fairing",
        approvalDate = "04 MAR 2021",
        effectivity = "ALL",
        ni = "8",
        nr = "6",
        placardRequired = true,
        maintenanceRequired = false,
        summaryCondition = "One or two may be missing provided that:",
        conditions =
          listOf(
            "(a) Aircraft is not operated into known or forecast icing conditions, and",
            "(b) Only one fairing may be missing per half wing (left and right), and",
            "(c) In case of FWD part of the fairing missing, it is necessary to remove aft parts of the fairing at the same location.",
          ),
        noIcing = true,
        operationalReminder =
          "Maks. 1 fairing hilang per setengah sayap; lepas bagian aft jika bagian FWD hilang.",
      ),
      CdlItem(
        id = "27.02",
        chapter = AtaChapter.ATA_27,
        title = "Flap Lower Surface Trailing Edge",
        approvalDate = "20 FEB 2020",
        effectivity = "ALL",
        ni = "10",
        nr = "9",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition = "One may be missing.",
      ),
      // ATA 32 LANDING GEAR
      CdlItem(
        id = "32.01",
        chapter = AtaChapter.ATA_32,
        title = "Main Gear Door",
        approvalDate = "04 MAR 2021",
        effectivity = "ALL",
        ni = "2",
        nr = "1",
        placardRequired = true,
        maintenanceRequired = false,
        summaryCondition = "One may be missing provided that:",
        conditions =
          listOf(
            "(a) Maximum speed is 200 kt, and",
            "(b) The aircraft is not operated into forecast or known icing conditions.",
          ),
        notes =
          listOf(
            "The associated foldable doors must be removed.",
            "In this situation, the main gear door and the foldable doors are considered as one item.",
          ),
        maxSpeedKt = 200,
        noIcing = true,
        operationalReminder =
          "Associated foldable doors wajib dilepas; dihitung sebagai 1 item bersama 32.02.",
      ),
      CdlItem(
        id = "32.02",
        chapter = AtaChapter.ATA_32,
        title = "Main Gear Foldable Doors",
        approvalDate = "04 MAR 2021",
        effectivity = "ALL",
        ni = "4",
        nr = "2",
        placardRequired = true,
        maintenanceRequired = false,
        summaryCondition = "One or two may be missing provided that:",
        conditions =
          listOf(
            "(a) The missing parts are on the same side, and",
            "(b) Maximum speed is 200 kt, and",
            "(c) The aircraft is not operated into forecast or known icing conditions.",
          ),
        maxSpeedKt = 200,
        noIcing = true,
        operationalReminder = "Komponen yang hilang harus berada pada sisi yang sama.",
      ),
      CdlItem(
        id = "32.03",
        chapter = AtaChapter.ATA_32,
        title = "Nose Gear Forward Door",
        approvalDate = "04 MAR 2021",
        effectivity = "ALL",
        ni = "2",
        nr = "0",
        placardRequired = true,
        maintenanceRequired = false,
        summaryCondition =
          "One or both may be missing provided that the flight is done with gear down (Refer to DEV.2.12.1 Dispatch with Landing Gear Down).",
        gearDownOnly = true,
        operationalReminder = "Penerbangan wajib Gear Down (rujuk DEV.2.12.1).",
      ),
      CdlItem(
        id = "32.04",
        chapter = AtaChapter.ATA_32,
        title = "Nose Gear Aft Door",
        approvalDate = "10 AUG 2025",
        effectivity = "ALL",
        ni = "2",
        nr = "0",
        placardRequired = true,
        maintenanceRequired = false,
        summaryCondition = "One or both may be missing provided that:",
        conditions =
          listOf(
            "(a) Maximum speed is 200 kt, and",
            "(b) The aircraft is not operated into forecast or known icing conditions.",
          ),
        notes = listOf("Flying with one or both nose gear aft doors missing generates additional noise in the cockpit."),
        maxSpeedKt = 200,
        noIcing = true,
        operationalReminder = "Dapat menimbulkan kebisingan tambahan di kokpit.",
      ),
      CdlItem(
        id = "32.05",
        chapter = AtaChapter.ATA_32,
        title = "Cover Wheels",
        approvalDate = "07 MAR 2016",
        effectivity = "ALL",
        ni = "2",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition = "One or both may be missing.",
      ),
      CdlItem(
        id = "32.06",
        chapter = AtaChapter.ATA_32,
        title = "Brake Wear Indicator Pin by Wheel",
        approvalDate = "10 AUG 2025",
        effectivity = "ALL",
        ni = "2",
        nr = "1",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition = "May be inoperative or missing provided that:",
        conditions =
          listOf(
            "(a) The remaining pin indicates a brake wear within the limits, and",
            "(b) The brake stators and rotors pack are in good condition.",
          ),
        operationalReminder = "Pastikan pin tersisa dalam batas & brake stators/rotors baik.",
      ),
      // ATA 34 NAVIGATION
      CdlItem(
        id = "34.1",
        chapter = AtaChapter.ATA_34,
        title = "T2CAS Top Antenna Polyurethane Gasket",
        approvalDate = "04 MAR 2021",
        effectivity = "ALL",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "May be missing provided that the antenna is installed with screws P/N NAS 1101E3-13 and P/N NAS 11164-3K3.",
        notes =
          listOf(
            "IPC is not applicable, P/N references above are specific for CDL.",
            "May be combined with any other item listed in CDL-34 chapter.",
          ),
        operationalReminder = "Pasang antena dgn screw P/N NAS 1101E3-13 & NAS 11164-3K3.",
      ),
      CdlItem(
        id = "34.2",
        chapter = AtaChapter.ATA_34,
        title = "T2CAS Bottom Antenna Polyurethane Gasket",
        approvalDate = "04 MAR 2021",
        effectivity = "ALL",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "May be missing provided that the antenna is installed with screws P/N NAS 1101E3-13 and P/N NAS 11164-3K3.",
        notes =
          listOf(
            "IPC is not applicable, P/N references above are specific for CDL.",
            "May be combined with any other item listed in CDL-34 chapter.",
          ),
        operationalReminder = "Pasang antena dgn screw P/N NAS 1101E3-13 & NAS 11164-3K3.",
      ),
      CdlItem(
        id = "34.3",
        chapter = AtaChapter.ATA_34,
        title = "DME1 Antenna Polyurethane Gasket",
        approvalDate = "04 MAR 2021",
        effectivity = "ALL",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "May be missing provided that the antenna is installed with screws P/N NAS 1102-3-9.",
        notes =
          listOf(
            "IPC is not applicable, P/N references above are specific for CDL.",
            "May be combined with any other item listed in CDL-34 chapter.",
          ),
        operationalReminder = "Pasang antena dgn screw P/N NAS 1102-3-9.",
      ),
      CdlItem(
        id = "34.4",
        chapter = AtaChapter.ATA_34,
        title = "DME2 Antenna Polyurethane Gasket",
        approvalDate = "04 MAR 2021",
        effectivity = "ALL",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "May be missing provided that the antenna is installed with screws P/N NAS 1102-3-9.",
        notes =
          listOf(
            "IPC is not applicable, P/N references above are specific for CDL.",
            "May be combined with any other item listed in CDL-34 chapter.",
          ),
        operationalReminder = "Pasang antena dgn screw P/N NAS 1102-3-9.",
      ),
      CdlItem(
        id = "34.5",
        chapter = AtaChapter.ATA_34,
        title = "ATC1 Top Antenna Polyurethane Gasket",
        revisionTag = "REV",
        approvalDate = "30 JUN 2026",
        effectivity = "1340-1438",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "May be missing provided that the antenna is installed with screws P/N NAS 1102-3-10.",
        notes =
          listOf(
            "IPC is not applicable, P/N references above are specific for CDL.",
            "May be combined with any other item listed in CDL-34 chapter.",
          ),
        operationalReminder = "MSN 1340-1438 · Pasang antena dgn screw P/N NAS 1102-3-10.",
      ),
      CdlItem(
        id = "34.6",
        chapter = AtaChapter.ATA_34,
        title = "ATC1 Bottom Antenna Polyurethane Gasket",
        revisionTag = "NEW",
        approvalDate = "30 JUN 2026",
        effectivity = "1340-1438",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "May be missing provided that the antenna is installed with screws P/N NAS 1102-3-10.",
        notes =
          listOf(
            "IPC is not applicable, P/N references above are specific for CDL.",
            "May be combined with any other item listed in CDL-34 chapter.",
          ),
        operationalReminder = "MSN 1340-1438 · Pasang antena dgn screw P/N NAS 1102-3-10.",
      ),
      CdlItem(
        id = "34.7",
        chapter = AtaChapter.ATA_34,
        title = "ATC2 Top Antenna Polyurethane Gasket",
        revisionTag = "REV",
        approvalDate = "30 JUN 2026",
        effectivity = "1340-1438",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "May be missing provided that the antenna is installed with screws P/N NAS 1102-3-10.",
        notes =
          listOf(
            "IPC is not applicable, P/N references above are specific for CDL.",
            "May be combined with any other item listed in CDL-34 chapter.",
          ),
        operationalReminder = "MSN 1340-1438 · Pasang antena dgn screw P/N NAS 1102-3-10.",
      ),
      CdlItem(
        id = "34.8",
        chapter = AtaChapter.ATA_34,
        title = "ATC2 Bottom Antenna Polyurethane Gasket",
        revisionTag = "NEW",
        approvalDate = "30 JUN 2026",
        effectivity = "1340-1438",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "May be missing provided that the antenna is installed with screws P/N NAS 1102-3-10.",
        notes =
          listOf(
            "IPC is not applicable, P/N references above are specific for CDL.",
            "May be combined with any other item listed in CDL-34 chapter.",
          ),
        operationalReminder = "MSN 1340-1438 · Pasang antena dgn screw P/N NAS 1102-3-10.",
      ),
      CdlItem(
        id = "34.9",
        chapter = AtaChapter.ATA_34,
        title = "ADF1 Antenna Polyurethane Gasket",
        approvalDate = "04 MAR 2021",
        effectivity = "ALL",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "May be missing provided that the antenna is installed with screws P/N NAS 1101-3-26 and P/N NAS 1101-3-22.",
        notes =
          listOf(
            "IPC is not applicable, P/N references above are specific for CDL.",
            "May be combined with any other item listed in CDL-34 chapter.",
          ),
        operationalReminder = "Pasang antena dgn screw P/N NAS 1101-3-26 & NAS 1101-3-22.",
      ),
      CdlItem(
        id = "34.10",
        chapter = AtaChapter.ATA_34,
        title = "ADF2 Antenna Polyurethane Gasket",
        approvalDate = "04 MAR 2021",
        effectivity = "1119-1438",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "May be missing provided that the antenna is installed with screws P/N NAS 1101-3-26 and P/N NAS 1101-3-22.",
        notes =
          listOf(
            "IPC is not applicable, P/N references above are specific for CDL.",
            "May be combined with any other item listed in CDL-34 chapter.",
          ),
        operationalReminder =
          "MSN 1119-1438 · Pasang antena dgn screw P/N NAS 1101-3-26 & NAS 1101-3-22.",
      ),
      // ATA 52 DOORS
      CdlItem(
        id = "52.1",
        chapter = AtaChapter.ATA_52,
        title = "Access Door to GPU Connector (DC or ACW)",
        approvalDate = "07 MAR 2016",
        effectivity = "ALL",
        ni = "2",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition = "One or both may be missing.",
      ),
      CdlItem(
        id = "52.2",
        chapter = AtaChapter.ATA_52,
        title = "Access Door to Refueling Panel",
        approvalDate = "20 FEB 2020",
        effectivity = "ALL",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "May be missing provided that C/B FUEL/RCP is pulled to prevent the discharge of the battery. Push C/B back for refueling only.",
        operationalReminder = "Tarik C/B FUEL/RCP; tekan kembali hanya saat pengisian bahan bakar.",
      ),
      CdlItem(
        id = "52.3",
        chapter = AtaChapter.ATA_52,
        title = "Access Door to Refueling Point",
        approvalDate = "07 MAR 2016",
        effectivity = "ALL",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "May be missing provided after tank refueling, make sure that no fuel remains in the refuel pipe.",
        operationalReminder = "Setelah refueling, pastikan tidak ada sisa fuel di refuel pipe.",
      ),
      CdlItem(
        id = "52.4",
        chapter = AtaChapter.ATA_52,
        title = "Access Door to Hydraulic Bay",
        approvalDate = "05 JUL 2019",
        effectivity = "ALL",
        ni = "7",
        nr = "6",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition = "One may be missing.",
      ),
      CdlItem(
        id = "52.5",
        chapter = AtaChapter.ATA_52,
        title = "Access Door to Water Service Panel",
        approvalDate = "07 MAR 2016",
        effectivity = "ALL",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition = "May be missing.",
      ),
      CdlItem(
        id = "52.6",
        chapter = AtaChapter.ATA_52,
        title = "Access Door to Toilet Service Panel",
        revisionTag = "REV",
        approvalDate = "30 JUN 2026",
        effectivity = "ALL",
        ni = "1",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition = "May be missing.",
        notes = listOf("Flying with missing access door may generate noise in the lavatory."),
        operationalReminder = "Dapat menimbulkan kebisingan di lavatory.",
      ),
      CdlItem(
        id = "52.7",
        chapter = AtaChapter.ATA_52,
        title = "Access Door to Tail Cone Bay",
        approvalDate = "04 MAR 2021",
        effectivity = "ALL",
        ni = "1",
        nr = "0",
        placardRequired = true,
        maintenanceRequired = false,
        summaryCondition = "May be missing provided that:",
        conditions =
          listOf(
            "(a) Maximum speed is 200 kt, and",
            "(b) The aircraft is not operated into forecast or known icing/rain conditions.",
          ),
        maxSpeedKt = 200,
        noIcing = true,
        noRain = true,
      ),
      CdlItem(
        id = "52.8",
        chapter = AtaChapter.ATA_52,
        title = "Jacking Point Covers",
        approvalDate = "07 MAR 2016",
        effectivity = "ALL",
        ni = "-",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition = "May be missing.",
      ),
      // ATA 53 FUSELAGE
      CdlItem(
        id = "53.1",
        chapter = AtaChapter.ATA_53,
        title = "Wing-Fuselage Fairing (Karman) Brush",
        approvalDate = "07 MAR 2016",
        effectivity = "ALL",
        ni = "4",
        nr = "0",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition = "One or more may be missing.",
        notes = listOf("A damaged brush must be removed."),
        operationalReminder = "Brush yang rusak wajib dilepas.",
      ),
      // ATA 55 STABILIZER
      CdlItem(
        id = "55.1",
        chapter = AtaChapter.ATA_55,
        title = "Vertical Stabilizer Attach Fitting Rubber Plug",
        approvalDate = "04 AUG 2023",
        effectivity = "ALL",
        ni = "8",
        nr = "6",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "One may be missing per side provided that the hole(s) is(are) covered with high speed tape.",
        operationalReminder = "Maks. 1 per sisi; tutup lubang dengan high speed tape.",
      ),
      // ATA 61 PROPELLER
      CdlItem(
        id = "61.01",
        chapter = AtaChapter.ATA_61,
        title = "Propeller Spinner",
        approvalDate = "04 MAR 2021",
        effectivity = "ALL",
        ni = "2",
        nr = "1",
        placardRequired = true,
        maintenanceRequired = false,
        summaryCondition =
          "One may be missing provided that the aircraft is not operated into forecast or known icing conditions.",
        noIcing = true,
      ),
      // ATA 79 OIL
      CdlItem(
        id = "79.01",
        chapter = AtaChapter.ATA_79,
        title = "Engine Oil Cooler Flap",
        approvalDate = "07 MAR 2016",
        effectivity = "ALL",
        ni = "4",
        nr = "3",
        placardRequired = false,
        maintenanceRequired = false,
        summaryCondition =
          "One may be missing provided Flap is removed and engine oil parameters are monitored throughout the flight.",
        operationalReminder = "Flap wajib dilepas & pantau parameter oli mesin sepanjang penerbangan.",
      ),
    )

  private val itemsById: Map<String, CdlItem> = items.associateBy { it.id }

  fun getItem(id: String): CdlItem? = itemsById[id]

  fun evaluateDispatch(selectedIds: Set<String>): DispatchEvaluation {
    val selected = items.filter { it.id in selectedIds }
    if (selected.isEmpty()) {
      return DispatchEvaluation(
        status = DispatchStatus.IDLE,
        selectedItems = emptyList(),
        countedTotalItems = 0,
        maxTotalOk = true,
        maxPerAtaOk = true,
        violatingChapters = emptyList(),
        staticDischargerExemptUsed = false,
        mainGearCombinedUsed = false,
        navCombinedRuleUsed = false,
        maxSpeedKt = null,
        noIcing = false,
        noRain = false,
        gearDownOnly = false,
        placardItems = emptyList(),
        operationalReminders = emptyList(),
      )
    }

    val hasStaticDischarger = "23.01" in selectedIds
    val hasMainGearPair = "32.01" in selectedIds && "32.02" in selectedIds

    // Section 2.01: Static dischargers are not accounted for in both limitations.
    val nonExemptItems = selected.filterNot { it.id == "23.01" }

    // Section 32.01 Note: When Main Gear Door (32.01) is missing, associated foldable doors (32.02)
    // must be removed and both are considered as one item.
    val countedTotal =
      if (hasMainGearPair) {
        nonExemptItems.size - 1
      } else {
        nonExemptItems.size
      }

    val maxTotalOk = countedTotal <= 2

    val navItems = nonExemptItems.filter { it.chapter == AtaChapter.ATA_34 }
    val navCombinedUsed = navItems.size > 1

    val violatingChapters = mutableListOf<AtaChapter>()
    nonExemptItems
      .groupBy { it.chapter }
      .forEach { (chapter, chapterItems) ->
        when (chapter) {
          AtaChapter.ATA_34 -> {
            // Note on all 34.x items: "May be combined with any other item listed in CDL-34 chapter."
          }
          AtaChapter.ATA_32 -> {
            val effectiveCount =
              if (hasMainGearPair) chapterItems.size - 1 else chapterItems.size
            if (effectiveCount > 1) {
              violatingChapters.add(chapter)
            }
          }
          else -> {
            if (chapterItems.size > 1) {
              violatingChapters.add(chapter)
            }
          }
        }
      }

    val maxPerAtaOk = violatingChapters.isEmpty()
    val status =
      if (maxTotalOk && maxPerAtaOk) DispatchStatus.ALLOWED else DispatchStatus.PROHIBITED

    val minMaxSpeed = selected.mapNotNull { it.maxSpeedKt }.minOrNull()
    val noIcing = selected.any { it.noIcing }
    val noRain = selected.any { it.noRain }
    val gearDownOnly = selected.any { it.gearDownOnly }
    val placardItems = selected.filter { it.placardRequired }
    val reminders =
      selected.mapNotNull { item ->
        item.operationalReminder?.let { reminder -> item.id to reminder }
      }

    return DispatchEvaluation(
      status = status,
      selectedItems = selected,
      countedTotalItems = countedTotal,
      maxTotalOk = maxTotalOk,
      maxPerAtaOk = maxPerAtaOk,
      violatingChapters = violatingChapters,
      staticDischargerExemptUsed = hasStaticDischarger,
      mainGearCombinedUsed = hasMainGearPair,
      navCombinedRuleUsed = navCombinedUsed,
      maxSpeedKt = minMaxSpeed,
      noIcing = noIcing,
      noRain = noRain,
      gearDownOnly = gearDownOnly,
      placardItems = placardItems,
      operationalReminders = reminders,
    )
  }
}
