package com.wordlight.android.utils

/**
 * Utility class for Japanese text conversion
 * Handles Romaji to Hiragana/Katakana conversion
 */
object JapaneseConverter {

    private val romajiToHiragana = mapOf(
        // Basic vowels
        "a" to "あ", "i" to "い", "u" to "う", "e" to "え", "o" to "お",

        // K row
        "ka" to "か", "ki" to "き", "ku" to "く", "ke" to "け", "ko" to "こ",
        "kya" to "きゃ", "kyu" to "きゅ", "kyo" to "きょ",

        // S row
        "sa" to "さ", "si" to "し", "shi" to "し", "su" to "す", "se" to "せ", "so" to "そ",
        "sya" to "しゃ", "sha" to "しゃ", "syu" to "しゅ", "shu" to "しゅ", "syo" to "しょ", "sho" to "しょ",

        // T row
        "ta" to "た", "ti" to "ち", "chi" to "ち", "tu" to "つ", "tsu" to "つ", "te" to "て", "to" to "と",
        "tya" to "ちゃ", "cha" to "ちゃ", "tyu" to "ちゅ", "chu" to "ちゅ", "tyo" to "ちょ", "cho" to "ちょ",

        // N row
        "na" to "な", "ni" to "に", "nu" to "ぬ", "ne" to "ね", "no" to "の",
        "nya" to "にゃ", "nyu" to "にゅ", "nyo" to "にょ",
        "nn" to "ん", "n'" to "ん",

        // H row
        "ha" to "は", "hi" to "ひ", "hu" to "ふ", "fu" to "ふ", "he" to "へ", "ho" to "ほ",
        "hya" to "ひゃ", "hyu" to "ひゅ", "hyo" to "ひょ",

        // M row
        "ma" to "ま", "mi" to "み", "mu" to "む", "me" to "め", "mo" to "も",
        "mya" to "みゃ", "myu" to "みゅ", "myo" to "みょ",

        // Y row
        "ya" to "や", "yu" to "ゆ", "yo" to "よ",

        // R row
        "ra" to "ら", "ri" to "り", "ru" to "る", "re" to "れ", "ro" to "ろ",
        "rya" to "りゃ", "ryu" to "りゅ", "ryo" to "りょ",

        // W row
        "wa" to "わ", "wo" to "を",

        // G row (dakuten)
        "ga" to "が", "gi" to "ぎ", "gu" to "ぐ", "ge" to "げ", "go" to "ご",
        "gya" to "ぎゃ", "gyu" to "ぎゅ", "gyo" to "ぎょ",

        // Z row (dakuten)
        "za" to "ざ", "zi" to "じ", "ji" to "じ", "zu" to "ず", "ze" to "ぜ", "zo" to "ぞ",
        "zya" to "じゃ", "ja" to "じゃ", "zyu" to "じゅ", "ju" to "じゅ", "zyo" to "じょ", "jo" to "じょ",

        // D row (dakuten)
        "da" to "だ", "di" to "ぢ", "du" to "づ", "de" to "で", "do" to "ど",
        "dya" to "ぢゃ", "dyu" to "ぢゅ", "dyo" to "ぢょ",

        // B row (dakuten)
        "ba" to "ば", "bi" to "び", "bu" to "ぶ", "be" to "べ", "bo" to "ぼ",
        "bya" to "びゃ", "byu" to "びゅ", "byo" to "びょ",

        // P row (handakuten)
        "pa" to "ぱ", "pi" to "ぴ", "pu" to "ぷ", "pe" to "ぺ", "po" to "ぽ",
        "pya" to "ぴゃ", "pyu" to "ぴゅ", "pyo" to "ぴょ",

        // Small kana
        "xa" to "ぁ", "xi" to "ぃ", "xu" to "ぅ", "xe" to "ぇ", "xo" to "ぉ",
        "xya" to "ゃ", "xyu" to "ゅ", "xyo" to "ょ",
        "xtu" to "っ", "xtsu" to "っ",
        "la" to "ぁ", "li" to "ぃ", "lu" to "ぅ", "le" to "ぇ", "lo" to "ぉ",
        "lya" to "ゃ", "lyu" to "ゅ", "lyo" to "ょ",
        "ltu" to "っ", "ltsu" to "っ",

        // Special combinations
        "fa" to "ふぁ", "fi" to "ふぃ", "fe" to "ふぇ", "fo" to "ふぉ",
        "ti" to "てぃ", "di" to "でぃ",
        "va" to "ゔぁ", "vi" to "ゔぃ", "vu" to "ゔ", "ve" to "ゔぇ", "vo" to "ゔぉ",

        // Punctuation
        "-" to "ー", "," to "、", "." to "。"
    )

    private val hiraganaToKatakana = mapOf(
        "あ" to "ア", "い" to "イ", "う" to "ウ", "え" to "エ", "お" to "オ",
        "か" to "カ", "き" to "キ", "く" to "ク", "け" to "ケ", "こ" to "コ",
        "さ" to "サ", "し" to "シ", "す" to "ス", "せ" to "セ", "そ" to "ソ",
        "た" to "タ", "ち" to "チ", "つ" to "ツ", "て" to "テ", "と" to "ト",
        "な" to "ナ", "に" to "ニ", "ぬ" to "ヌ", "ね" to "ネ", "の" to "ノ",
        "は" to "ハ", "ひ" to "ヒ", "ふ" to "フ", "へ" to "ヘ", "ほ" to "ホ",
        "ま" to "マ", "み" to "ミ", "む" to "ム", "め" to "メ", "も" to "モ",
        "や" to "ヤ", "ゆ" to "ユ", "よ" to "ヨ",
        "ら" to "ラ", "り" to "リ", "る" to "ル", "れ" to "レ", "ろ" to "ロ",
        "わ" to "ワ", "を" to "ヲ", "ん" to "ン",
        "が" to "ガ", "ぎ" to "ギ", "ぐ" to "グ", "げ" to "ゲ", "ご" to "ゴ",
        "ざ" to "ザ", "じ" to "ジ", "ず" to "ズ", "ぜ" to "ゼ", "ぞ" to "ゾ",
        "だ" to "ダ", "ぢ" to "ヂ", "づ" to "ヅ", "で" to "デ", "ど" to "ド",
        "ば" to "バ", "び" to "ビ", "ぶ" to "ブ", "べ" to "ベ", "ぼ" to "ボ",
        "ぱ" to "パ", "ぴ" to "ピ", "ぷ" to "プ", "ぺ" to "ペ", "ぽ" to "ポ",
        "ぁ" to "ァ", "ぃ" to "ィ", "ぅ" to "ゥ", "ぇ" to "ェ", "ぉ" to "ォ",
        "ゃ" to "ャ", "ゅ" to "ュ", "ょ" to "ョ", "っ" to "ッ",
        "ゔ" to "ヴ", "ー" to "ー"
    )

    /**
     * Convert romaji text to hiragana
     */
    fun romajiToHiragana(romaji: String): ConversionResult {
        val result = StringBuilder()
        var remaining = romaji.lowercase()

        while (remaining.isNotEmpty()) {
            var matched = false

            // Handle double consonants (small tsu)
            if (remaining.length >= 2) {
                val firstTwo = remaining.substring(0, 2)
                if (firstTwo[0] == firstTwo[1] && firstTwo[0] in "ksthmyrwgzdbp") {
                    result.append("っ")
                    remaining = remaining.substring(1)
                    matched = true
                    continue
                }
            }

            // Try to match longest romaji first (up to 4 characters)
            for (len in minOf(4, remaining.length) downTo 1) {
                val substr = remaining.substring(0, len)
                val hiragana = romajiToHiragana[substr]
                if (hiragana != null) {
                    result.append(hiragana)
                    remaining = remaining.substring(len)
                    matched = true
                    break
                }
            }

            // Handle 'n' before non-vowel/non-y
            if (!matched && remaining.startsWith("n") && remaining.length >= 2) {
                val nextChar = remaining[1]
                if (nextChar !in "aiueoy") {
                    result.append("ん")
                    remaining = remaining.substring(1)
                    matched = true
                }
            }

            // If no match, keep the character as-is
            if (!matched) {
                // Return partial result with remaining romaji
                return ConversionResult(
                    converted = result.toString(),
                    remaining = remaining,
                    isComplete = false
                )
            }
        }

        return ConversionResult(
            converted = result.toString(),
            remaining = "",
            isComplete = true
        )
    }

    /**
     * Convert hiragana to katakana
     */
    fun hiraganaToKatakana(hiragana: String): String {
        return hiragana.map { char ->
            hiraganaToKatakana[char.toString()] ?: char.toString()
        }.joinToString("")
    }

    /**
     * Convert katakana to hiragana
     */
    fun katakanaToHiragana(katakana: String): String {
        val katakanaToHiraganaMap = hiraganaToKatakana.entries.associate { (k, v) -> v to k }
        return katakana.map { char ->
            katakanaToHiraganaMap[char.toString()] ?: char.toString()
        }.joinToString("")
    }

    data class ConversionResult(
        val converted: String,
        val remaining: String,
        val isComplete: Boolean
    )
}
