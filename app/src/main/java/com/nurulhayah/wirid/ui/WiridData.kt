// Dibuat otomatis oleh tools/gen_android.py dari berkas "Wirid Aplikasi". Jangan disunting dengan tangan.
package com.nurulhayah.wirid.ui

object WiridData {
    val bab: List<Bab> = listOf(
        Bab("اَلْأَسْمَاءُ الْحُسْنَى", "Asmaul Husna", "dzikir", "star8"),
        Bab("اَلذِّكْرُ قَبْلَ الْفَجْرِ", "Dzikir Sebelum Fajar", "dzikir", "moon"),
        Bab("اَلدُّعَاءُ بَعْدَ صَلَاةِ الْفَجْرِ", "Doa Setelah Shalat Subuh", "doa", "sunrise"),
        Bab("وِرْدٌ بَعْدَ صَلَاةِ الْمَكْتُوْبَةِ", "Wirid Setelah Shalat Maktubah", "dzikir", "beads"),
        Bab("هَذِهِ الْقَصِيْدَةُ لِلْحَبِيْبِ أَبُوْ بَكْرٍ السَّقَافِ", "Qasidah Habib Abu Bakar as-Saqqaf", "qasidah", "quill"),
        Bab("اَلدُّعَاءُ بَعْدَ الصَّلاَةِ", "Doa Setelah Shalat", "doa", "mihrab"),
        Bab("صَلاَةُ الضُّحَى", "Shalat Dhuha", "dzikir", "sun"),
        Bab("سُوْرَةُ الْوَاقِعَةِ", "Surah Al-Waqi’ah", "surah", "book"),
        Bab("اَلدُّعَاءُ بَعْدَ قِرَاءَةِ سُوْرَةِ اَلْوَاقِعَةِ", "Doa Setelah Membaca Al-Waqi’ah", "doa", "bookspark"),
        Bab("رَاتِبُ الْعَــطَّاسِ", "Ratib Al-Attas", "ratib", "lantern"),
        Bab("قَصِيْدَةٌ لِسَيِّدِنَا الْإِمَامِ لِقُطْبِ فَخِيْرِ الْوُجُوْدِ اَلشَّيْخِ أَبِي بَكْرٍ بْنِ سَالِمٍ صَاحِبِ عَيْنَاتٍ رَضِيَ اللهُ عَنْهُ", "Qasidah Syaikh Abu Bakar bin Salim", "qasidah", "scroll"),
        Bab("فُوْجِيَانْ صَلاَةِ الْمَغْرِبِ", "Pujian Shalat Maghrib", "qasidah", "sunset"),
        Bab("اَلصَّلاَةُ الطِّبِّيَّةُ", "Shalawat Thibbiyyah", "qasidah", "heart"),
        Bab("اَلْقِرَاءَةُ عِنْدَ حُضُوْرِ الشَّيْخِ", "Bacaan Saat Hadirnya Syaikh", "dzikir", "gate"),
        Bab("رَاتِبُ الْحَدَّادِ", "Ratib Al-Haddad", "ratib", "lamp"),
        Bab("فُوْجِيَانْ صَلاَةِ الْعِشَاءِ", "Pujian Shalat Isya", "qasidah", "night"),
        Bab("عَقِيْدَةُ الْعَوَّامِ", "Aqidatul Awam", "qasidah", "shield"),
        Bab("سُوْرَةُ الْمُلْكِ", "Surah Al-Mulk", "surah", "crown"),
        Bab("سُوْرَةُ يٰسٓ", "Surah Yasin", "surah", "bookheart"),
        Bab("تَهْلِيْلٌ", "Tahlil", "dzikir", "halaqah"),
        Bab("دُعَاءُ التَّهْلِيْلِ", "Doa Tahlil", "doa", "mihrabspark"),
        Bab("هَذِهِ مَنَاقِبُ سَيِّدِنَا عَبْدِ الْقَادِرِ كَثِيْرِ النَّفْعِ", "Manaqib Syaikh Abdul Qadir", "ratib", "medal"),
        Bab("اَلصَّلاَةُ الْبُشْرَى", "Shalawat Busyra", "qasidah", "sparkles"),
        Bab("نَيْلُ الْمُنَى فِي الْإِسْتِغَاثَةِ بِالْأَسْمَاءِ الْحُسْنَى", "Nailul Muna", "qasidah", "star16"),
        Bab("قَصِيْدَةُ الْبُرْدَةِ", "Qasidah Burdah", "qasidah", "dome"),
        Bab("اَلدُّعَاءُ بَعْدَ قِرَاءَةِ الْبُرْدَةِ", "Doa Setelah Membaca Burdah", "doa", "bowl"),
        Bab("قِرَاءَةُ الْبِلَالِ فِي صَلَاةِ التَّرَاوِيحِ", "Bacaan Bilal Sholat Tarawih", "dzikir", "minaret"),
    )
    val kategori: List<Pair<String, String>> = listOf("semua" to "Semua", "dzikir" to "Dzikir & Wirid", "doa" to "Doa", "surah" to "Surah", "ratib" to "Ratib & Manaqib", "qasidah" to "Qasidah & Shalawat")
    val sampul: List<String> = listOf("مجموعة الأوراد", "المقروأت اليومية التي يواظبها", "طلبة المعهد نور الحياة الأربعة للدراسات الإسلامية", "شيكداغ - لوراكوغ - كونينجان", "جاوة الغربية", "تحت سيادة الشيخ الحاج جعفر الطيار", "وأبي محمد فكري إسلامي عارف", "مدير المعهد نور الحياة الأربعة للدراسات الإسلامية", "الناشر:", "لجنة التأليف والنشر نور الحياة الأربعة", "حقوق الطبع محفوظة", "سنة الطباعة: 2025")
}
