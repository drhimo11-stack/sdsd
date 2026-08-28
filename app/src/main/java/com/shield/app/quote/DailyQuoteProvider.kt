package com.shield.app.quote

import com.shield.app.R
import java.util.concurrent.atomic.AtomicInteger

data class Quote(val text: String, val prefixRes: Int, val reference: String? = null)

object DailyQuoteProvider {
    private val index = AtomicInteger(0)

    private val quotes: List<Quote> = listOf(
        // --- Quran ---
        Quote("وَمَن يَتَّقِ ٱللَّهَ يَجۡعَل لَّهُۥ مَخۡرَجࣰا وَيَرۡزُقۡهُ مِنۡ حَيۡثُ لَا يَحۡتَسِبُ", R.string.quote_quran_prefix, "الطلاق: ٢-٣"),
        Quote("إِنَّ ٱللَّهَ لَا يُغَيِّرُ مَا بِقَوۡمٍ حَتَّىٰ يُغَيِّرُواْ مَا بِأَنفُسِهِمۡ", R.string.quote_quran_prefix, "الرعد: ١١"),
        Quote("وَأَنِ ٱسۡتَغۡفِرُواْ رَبَّكُمۡ ثُمَّ تُوبُواْ إِلَيۡهِ يُمَتِّعۡكُم مَّتَٰعًا حَسَنًا", R.string.quote_quran_prefix, "هود: ٣"),
        Quote("وَقُل رَّبِّ أَعُوذُ بِكَ مِنۡ هَمَزَٰتِ ٱلشَّيَٰطِينِ", R.string.quote_quran_prefix, "المؤمنون: ٩٧"),
        Quote("قُل لِّلۡمُؤۡمِنِينَ يَغُضُّواْ مِنۡ أَبۡصَٰرِهِمۡ", R.string.quote_quran_prefix, "النور: ٣٠"),
        // --- Hadith ---
        Quote("اتق الله حيثما كنت، وأتبع السيئة الحسنة تمحها، وخالق الناس بخلق حسن", R.string.quote_hadith_prefix, "رواه الترمذي"),
        Quote("من ترك شيئًا لله عوضه الله خيرًا منه", R.string.quote_hadith_prefix, "حديث قدسي"),
        Quote("احفظ الله يحفظك، احفظ الله تجده تجاهك", R.string.quote_hadith_prefix, "رواه الترمذي"),
        Quote("الكيس من دان نفسه وعمل لما بعد الموت", R.string.quote_hadith_prefix, "رواه الترمذي"),
        // --- General ---
        Quote("العادة هي الجسر الذي يعبر به الإنسان من الرغبة إلى الفعل.", R.string.quote_general_prefix),
        Quote("كل مرة تختار فيها الصواب بدلاً من السهل، تبني شخصية أقوى.", R.string.quote_general_prefix),
        Quote("الانضباط هو أن تتذكر ما تريده فعلاً لا ما تريده الآن.", R.string.quote_general_prefix),
        Quote("أنت أقوى من رغباتك — فقط امنح نفسك دقيقة واحدة قبل الاستسلام.", R.string.quote_general_prefix),
        Quote("كل دقيقة تقاوم فيها الإغراء هي دقيقة تضيفها إلى حريتك.", R.string.quote_general_prefix),
        Quote("التحرر يبدأ من اللحظة التي تقرر فيها ألا تعود عبدًا لعادة.", R.string.quote_general_prefix),
        Quote("أنت لست ملزمًا بأن تكون من كنت بالأمس.", R.string.quote_general_prefix)
    )

    fun next(): Quote = quotes[index.getAndIncrement() % quotes.size]
    val count: Int get() = quotes.size
}
