package com.twkcpns.latihan

/**
 * Sub materi TWK (mengikuti kisi-kisi SKD CPNS):
 * Nasionalisme, Integritas, Bela Negara, Pilar Negara (Pancasila, UUD 1945, NKRI,
 * Bhinneka Tunggal Ika), dan Bahasa Indonesia.
 */
data class Topic(
    val id: String,
    val name: String,
    val group: String,
    val focus: String
)

object Topics {
    const val ALL = "ALL"

    val list: List<Topic> = listOf(
        Topic(
            ALL, "Semua Sub Materi", "",
            "Soal campuran dari seluruh sub materi TWK."
        ),
        Topic(
            "NASIONALISME", "Nasionalisme", "Sub Materi TWK",
            "Sejarah pergerakan nasional (Budi Utomo, Sumpah Pemuda, proklamasi kemerdekaan), tokoh dan pahlawan nasional, semangat kebangsaan, cinta tanah air, patriotisme, serta sikap nasionalis di era globalisasi."
        ),
        Topic(
            "INTEGRITAS", "Integritas", "Sub Materi TWK",
            "Kejujuran, antikorupsi dan nilai-nilai antikorupsi, gratifikasi, konflik kepentingan, kode etik dan netralitas ASN, pelayanan publik, tanggung jawab, disiplin, serta kasus situasional yang menuntut sikap berintegritas."
        ),
        Topic(
            "BELA_NEGARA", "Bela Negara", "Sub Materi TWK",
            "Dasar hukum bela negara (UUD 1945 Pasal 27 ayat 3 dan Pasal 30, UU Pertahanan Negara), nilai dasar dan bentuk bela negara, ancaman militer, nonmiliter dan hibrida, sistem pertahanan semesta, serta contoh bela negara dalam kehidupan sehari-hari."
        ),
        Topic(
            "BAHASA_INDONESIA", "Bahasa Indonesia", "Sub Materi TWK",
            "Ejaan (PUEBI/EYD), kata baku dan tidak baku, imbuhan, tanda baca, kalimat efektif, diksi, ragam bahasa, penulisan surat dinas, serta ide pokok dan simpulan paragraf."
        ),
        Topic(
            "PANCASILA", "Pancasila", "Pilar Negara",
            "Sejarah perumusan Pancasila (BPUPKI, PPKI, Piagam Jakarta), nilai dan makna tiap sila, Pancasila sebagai dasar negara, ideologi, dan pandangan hidup bangsa, serta penerapan nilai Pancasila dalam kehidupan."
        ),
        Topic(
            "UUD1945", "UUD 1945", "Pilar Negara",
            "Pembukaan dan batang tubuh UUD NRI 1945, amandemen, lembaga negara (MPR, DPR, DPD, Presiden, MA, MK, KY, BPK), hak asasi manusia, kewarganegaraan, dan hubungan pusat-daerah."
        ),
        Topic(
            "NKRI", "NKRI", "Pilar Negara",
            "Bentuk negara kesatuan, sejarah integrasi wilayah, wawasan nusantara, wilayah dan kedaulatan, otonomi daerah, batas wilayah, serta ancaman dan upaya menjaga keutuhan NKRI."
        ),
        Topic(
            "BHINNEKA", "Bhinneka Tunggal Ika", "Pilar Negara",
            "Makna dan sejarah semboyan Bhinneka Tunggal Ika, keberagaman suku, agama, budaya, dan bahasa, toleransi, kerukunan, multikulturalisme, dan kearifan lokal."
        )
    )

    fun byId(id: String): Topic = list.firstOrNull { it.id == id } ?: list.first()
}
