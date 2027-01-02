package com.interlinksudan.thbat2027.domain.features

/**
 * Stable identifiers for the approved top-level areas of Thbat.
 *
 * Keep this catalog independent from Compose and Android so that navigation,
 * persistence, and feature tests can share the same source of truth.
 */
enum class FeatureId(val route: String, val title: String) {
    PRAYER_TIMES("prayer-times", "مواقيت الصلاة"),
    ISLAMIC_OCCASIONS("islamic-occasions", "المناسبات الإسلامية"),
    QURAN("quran", "القرآن الكريم"),
    HADITH("hadith", "الأحاديث النبوية"),
    DUAS("duas", "الأدعية"),
    ADHKAR("adhkar", "الأذكار"),
    QIBLA("qibla", "القبلة")
}

enum class FeatureSectionId(val route: String, val title: String) {
    QURAN_READ_ONLY("read-only", "قراءة فقط"),
    QURAN_READ_AND_LISTEN("read-and-listen", "قراءة واستماع"),
    QURAN_LISTEN_ONLY("listen-only", "استماع فقط"),
    QURAN_TAFSIR("tafsir", "التفسير"),

    DUAS_FROM_QURAN("from-quran", "أدعية من القرآن"),
    DUAS_FROM_SUNNAH("from-sunnah", "أدعية من السنة"),
    PERSONAL_DUAS("personal", "أدعية شخصية"),

    ADHKAR_AWAKENING("awakening", "أذكار الاستيقاظ"),
    ADHKAR_MORNING("morning", "أذكار الصباح"),
    ADHKAR_PRAYER("prayer", "أذكار الصلاة"),
    ADHKAR_EVENING("evening", "أذكار المساء"),
    ADHKAR_SLEEP("sleep", "أذكار النوم"),
    ADHKAR_SITUATIONS("situations", "أذكار الأحوال"),

    HADITH_ETHICS("ethics", "الأخلاق والآداب"),
    HADITH_WORSHIP("worship", "العبادات"),
    HADITH_FAMILY_SOCIETY("family-society", "الأسرة والمجتمع"),
    HADITH_FAITH("faith", "الإيمان والعقيدة"),
    HADITH_ENCOURAGEMENT_WARNING("encouragement-warning", "الترغيب والترهيب"),
    HADITH_COMPREHENSIVE("comprehensive", "جوامع الكلم والأحاديث الجامعة")
}

data class FeatureSection(
    val id: FeatureSectionId,
    val description: String
)

data class FeatureDefinition(
    val id: FeatureId,
    val sections: List<FeatureSection> = emptyList()
)

object FeatureCatalog {
    val homeFeatures: List<FeatureId> = listOf(
        FeatureId.PRAYER_TIMES,
        FeatureId.ISLAMIC_OCCASIONS,
        FeatureId.HADITH,
        FeatureId.DUAS,
        FeatureId.ADHKAR,
        FeatureId.QIBLA
    )

    val quranTab: FeatureId = FeatureId.QURAN
    val settingsTabTitle: String = "الإعدادات"

    val definitions: Map<FeatureId, FeatureDefinition> = mapOf(
        FeatureId.QURAN to FeatureDefinition(
            FeatureId.QURAN,
            listOf(
                FeatureSection(FeatureSectionId.QURAN_READ_ONLY, "قراءة المصحف دون تشغيل التلاوة."),
                FeatureSection(FeatureSectionId.QURAN_READ_AND_LISTEN, "متابعة القراءة مع الاستماع للتلاوة."),
                FeatureSection(FeatureSectionId.QURAN_LISTEN_ONLY, "الاستماع إلى التلاوات دون عرض وضع القراءة."),
                FeatureSection(FeatureSectionId.QURAN_TAFSIR, "عرض تفسير الآيات ومعانيها.")
            )
        ),
        FeatureId.DUAS to FeatureDefinition(
            FeatureId.DUAS,
            listOf(
                FeatureSection(FeatureSectionId.DUAS_FROM_QURAN, "الأدعية الواردة في القرآن الكريم."),
                FeatureSection(FeatureSectionId.DUAS_FROM_SUNNAH, "الأدعية الثابتة في السنة النبوية."),
                FeatureSection(FeatureSectionId.PERSONAL_DUAS, "مساحة خاصة لحفظ الأدعية الشخصية.")
            )
        ),
        FeatureId.ADHKAR to FeatureDefinition(
            FeatureId.ADHKAR,
            listOf(
                FeatureSection(FeatureSectionId.ADHKAR_AWAKENING, "أذكار الاستيقاظ من النوم."),
                FeatureSection(FeatureSectionId.ADHKAR_MORNING, "أذكار الصباح."),
                FeatureSection(FeatureSectionId.ADHKAR_PRAYER, "الأذكار المرتبطة بالصلاة."),
                FeatureSection(FeatureSectionId.ADHKAR_EVENING, "أذكار المساء."),
                FeatureSection(FeatureSectionId.ADHKAR_SLEEP, "أذكار النوم."),
                FeatureSection(FeatureSectionId.ADHKAR_SITUATIONS, "أذكار الأحوال والمواقف اليومية.")
            )
        ),
        FeatureId.HADITH to FeatureDefinition(
            FeatureId.HADITH,
            listOf(
                FeatureSection(FeatureSectionId.HADITH_ETHICS, "أحاديث الصدق والأمانة والرحمة وحسن الخلق."),
                FeatureSection(FeatureSectionId.HADITH_WORSHIP, "أحاديث الصلاة والصيام والزكاة والحج والذكر."),
                FeatureSection(FeatureSectionId.HADITH_FAMILY_SOCIETY, "أحاديث الأسرة وصلة الرحم وحقوق المجتمع."),
                FeatureSection(FeatureSectionId.HADITH_FAITH, "أحاديث التوحيد والإخلاص والتوكل واليقين."),
                FeatureSection(FeatureSectionId.HADITH_ENCOURAGEMENT_WARNING, "أحاديث الترغيب في الخير والتحذير من الشر."),
                FeatureSection(FeatureSectionId.HADITH_COMPREHENSIVE, "الأحاديث الجامعة التي تتضمن أصولاً ومعاني كثيرة.")
            )
        )
    )

    fun definition(featureId: FeatureId): FeatureDefinition =
        definitions[featureId] ?: FeatureDefinition(featureId)
}
