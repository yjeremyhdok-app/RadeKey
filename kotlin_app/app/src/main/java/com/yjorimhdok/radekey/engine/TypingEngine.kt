package com.yjorimhdok.radekey.engine

import com.yjorimhdok.radekey.model.InputMode
import java.text.BreakIterator
import java.text.Normalizer
import java.util.Locale

/**
 * 1:1 port of src/utils/typingEngine.ts
 * Exact support for Tiếng Êđê (Rade), Tiếng Việt (Telex & VNI), and English.
 */
object TypingEngine {

    private data class BaseTone(val base: String, val tone: Int, val upper: Boolean)
    private data class VowelCluster(val start: Int, val end: Int, val vowels: List<String>)
    private data class TransformResult(val changed: Boolean, val result: String, val undone: Boolean = false)
    private data class PreserveUndo(val fromBase: String, val restoreKey: String)

    data class ActiveWord(val prefix: String, val word: String)
    data class EditResult(val text: String, val caret: Int)

    private val VOWEL_TABLE: Map<String, List<String>> = mapOf(
        "a" to listOf("a", "á", "à", "ả", "ã", "ạ"),
        "ă" to listOf("ă", "ắ", "ằ", "ẳ", "ẵ", "ặ"),
        "â" to listOf("â", "ấ", "ầ", "ẩ", "ẫ", "ậ"),
        "e" to listOf("e", "é", "è", "ẻ", "ẽ", "ẹ"),
        "ê" to listOf("ê", "ế", "ề", "ể", "ễ", "ệ"),
        "i" to listOf("i", "í", "ì", "ỉ", "ĩ", "ị"),
        "o" to listOf("o", "ó", "ò", "ỏ", "õ", "ọ"),
        "ô" to listOf("ô", "ố", "ồ", "ổ", "ỗ", "ộ"),
        "ơ" to listOf("ơ", "ớ", "ờ", "ở", "ỡ", "ợ"),
        "u" to listOf("u", "ú", "ù", "ủ", "ũ", "ụ"),
        "ư" to listOf("ư", "ứ", "ừ", "ử", "ữ", "ự"),
        "y" to listOf("y", "ý", "ỳ", "ỷ", "ỹ", "ỵ")
    )

    private val CHAR_TO_BASE_TONE: Map<String, BaseTone> = buildMap {
        for ((base, forms) in VOWEL_TABLE) {
            forms.forEachIndexed { idx, ch ->
                put(ch, BaseTone(base, idx, false))
                put(ch.uppercase(Locale.ROOT), BaseTone(base, idx, true))
            }
        }
    }

    private val TELEX_TONES: Map<String, Int> = mapOf(
        "s" to 1, "f" to 2, "r" to 3, "x" to 4, "j" to 5, "z" to 0
    )

    private val VNI_TONES: Map<String, Int> = mapOf(
        "1" to 1, "2" to 2, "3" to 3, "4" to 4, "5" to 5, "0" to 0
    )

    private val ACTIVE_WORD_REGEX = Regex("([\\p{L}\\u0300-\\u036f]+)$")
    private val ALPHA_ONLY_REGEX = Regex("^[a-zA-Z]$")
    private val ALPHANUM_REGEX = Regex("^[a-zA-Z0-9]$")
    private val LEADING_SPACE_REGEX = Regex("^\\s")

    private fun isVowelChar(ch: String): Boolean = CHAR_TO_BASE_TONE.containsKey(ch)

    private fun withTone(base: String, tone: Int, upper: Boolean): String {
        val forms = VOWEL_TABLE[base] ?: return if (upper) base.uppercase(Locale.ROOT) else base
        val out = forms.getOrElse(tone) { forms[0] }
        return if (upper) out.uppercase(Locale.ROOT) else out
    }

    private fun matchCase(target: String, sample: String): String {
        val isUpper = sample == sample.uppercase(Locale.ROOT) && sample != sample.lowercase(Locale.ROOT)
        return if (isUpper) target.uppercase(Locale.ROOT) else target
    }

    private fun extractCurrentWord(textBefore: String): ActiveWord {
        val match = ACTIVE_WORD_REGEX.find(textBefore) ?: return ActiveWord(textBefore, "")
        val word = match.groupValues[1]
        return ActiveWord(textBefore.substring(0, textBefore.length - word.length), word)
    }

    private fun findVowelCluster(word: String): VowelCluster? {
        val chars = word.map { it.toString() }
        var start = -1
        var end = -1
        for (i in chars.indices) {
            if (isVowelChar(chars[i])) {
                val lower = chars[i].lowercase(Locale.ROOT)
                val prev = if (i > 0) chars[i - 1].lowercase(Locale.ROOT) else ""
                val next = if (i + 1 < chars.size) chars[i + 1].lowercase(Locale.ROOT) else ""
                if (lower == "u" && prev == "q" && next.isNotEmpty() && isVowelChar(chars[i + 1])) {
                    continue
                }
                if (lower == "i" && prev == "g" && next.isNotEmpty() && isVowelChar(chars[i + 1])) {
                    continue
                }
                if (start == -1) start = i
                end = i
            } else if (start != -1) {
                break
            }
        }
        if (start == -1) return null
        return VowelCluster(start, end, chars.subList(start, end + 1))
    }

    private fun pickToneIndex(word: String, cluster: VowelCluster): Int {
        val bases = cluster.vowels.map { CHAR_TO_BASE_TONE[it]!!.base }
        val hasTrailingConsonant = cluster.end < word.length - 1
        if (bases.size == 1) return cluster.start

        val priority = setOf("ê", "ô", "ơ", "â", "ă", "ư")
        for (i in bases.indices) {
            if (bases[i] in priority) {
                if (bases[i] == "ư" && i + 1 < bases.size && bases[i + 1] == "ơ") {
                    return cluster.start + i + 1
                }
                return cluster.start + i
            }
        }

        if (bases.size == 2) {
            val pair = bases.joinToString("")
            if (pair == "oa" || pair == "oe" || pair == "uy") {
                return cluster.start + 1
            }
            return if (hasTrailingConsonant) cluster.start + 1 else cluster.start
        }
        return cluster.start + 1
    }

    private fun getCurrentTone(word: String): Int {
        for (ch in word) {
            val info = CHAR_TO_BASE_TONE[ch.toString()]
            if (info != null && info.tone != 0) return info.tone
        }
        return 0
    }

    private fun applyTone(word: String, tone: Int): String {
        val cluster = findVowelCluster(word) ?: return word
        val chars = word.map { it.toString() }.toMutableList()
        for (i in cluster.start..cluster.end) {
            val info = CHAR_TO_BASE_TONE[chars[i]]
            if (info != null) chars[i] = withTone(info.base, 0, info.upper)
        }
        if (tone != 0) {
            val targetIdx = pickToneIndex(word, cluster)
            val info = CHAR_TO_BASE_TONE[chars[targetIdx]]
            if (info != null) chars[targetIdx] = withTone(info.base, tone, info.upper)
        }
        return chars.joinToString("")
    }

    private fun transformLastMatchingVowel(
        word: String,
        matchBases: Set<String>,
        replacer: (String) -> String,
        preserveUndo: PreserveUndo? = null
    ): TransformResult {
        val chars = word.map { it.toString() }.toMutableList()
        for (i in chars.indices.reversed()) {
            val info = CHAR_TO_BASE_TONE[chars[i]] ?: continue
            if (info.base in matchBases) {
                chars[i] = withTone(replacer(info.base), info.tone, info.upper)
                val result = chars.joinToString("")
                val currentTone = getCurrentTone(result)
                return TransformResult(
                    changed = true,
                    result = if (currentTone != 0) applyTone(result, currentTone) else result
                )
            }
            if (preserveUndo != null && info.base == preserveUndo.fromBase) {
                val restored = when (preserveUndo.fromBase) {
                    "â", "ă" -> "a"
                    "ê" -> "e"
                    "ô", "ơ" -> "o"
                    else -> "u"
                }
                chars[i] = withTone(restored, info.tone, info.upper)
                return TransformResult(
                    changed = true,
                    result = chars.joinToString("") + preserveUndo.restoreKey,
                    undone = true
                )
            }
        }
        return TransformResult(changed = false, result = word)
    }

    private fun tryApplyUoHorn(word: String): String? {
        val chars = word.map { it.toString() }.toMutableList()
        for (i in chars.size - 2 downTo 0) {
            val c1 = CHAR_TO_BASE_TONE[chars[i]]
            val c2 = CHAR_TO_BASE_TONE[chars[i + 1]]
            if (c1 != null && c2 != null && c1.base == "u" && c2.base == "o") {
                chars[i] = withTone("ư", c1.tone, c1.upper)
                chars[i + 1] = withTone("ơ", c2.tone, c2.upper)
                val joined = chars.joinToString("")
                val tone = getCurrentTone(joined)
                return if (tone != 0) applyTone(joined, tone) else joined
            }
        }
        return null
    }

    private fun applyTelex(word: String, key: String): String {
        val lower = key.lowercase(Locale.ROOT)
        if (word.isEmpty()) {
            if (lower == "w") return if (key == "W") "Ư" else "ư"
            return key
        }

        if (lower == "d") {
            val last = word.last().toString()
            if (last == "d" || last == "D") return word.dropLast(1) + matchCase("đ", last)
            if (last == "đ" || last == "Đ") return word.dropLast(1) + matchCase("d", last) + key
            return word + key
        }

        if (lower == "a") {
            val res = transformLastMatchingVowel(word, setOf("a"), { "â" }, PreserveUndo("â", key))
            return if (res.changed) res.result else word + key
        }
        if (lower == "e") {
            val res = transformLastMatchingVowel(word, setOf("e"), { "ê" }, PreserveUndo("ê", key))
            return if (res.changed) res.result else word + key
        }
        if (lower == "o") {
            val res = transformLastMatchingVowel(word, setOf("o"), { "ô" }, PreserveUndo("ô", key))
            return if (res.changed) res.result else word + key
        }

        if (lower == "w") {
            tryApplyUoHorn(word)?.let { return it }
            val chars = word.map { it.toString() }.toMutableList()
            for (i in chars.indices.reversed()) {
                val info = CHAR_TO_BASE_TONE[chars[i]] ?: continue
                when (info.base) {
                    "u" -> { chars[i] = withTone("ư", info.tone, info.upper); return chars.joinToString("") }
                    "o" -> { chars[i] = withTone("ơ", info.tone, info.upper); return chars.joinToString("") }
                    "a" -> { chars[i] = withTone("ă", info.tone, info.upper); return chars.joinToString("") }
                    "ư" -> { chars[i] = withTone("u", info.tone, info.upper); return chars.joinToString("") + key }
                    "ơ" -> { chars[i] = withTone("o", info.tone, info.upper); return chars.joinToString("") + key }
                    "ă" -> { chars[i] = withTone("a", info.tone, info.upper); return chars.joinToString("") + key }
                }
            }
            return word + if (key == "W") "Ư" else "ư"
        }

        TELEX_TONES[lower]?.let { nextTone ->
            findVowelCluster(word) ?: return word + key
            val currentTone = getCurrentTone(word)
            if (nextTone == 0) {
                return if (currentTone != 0) applyTone(word, 0) else word + key
            }
            if (currentTone == nextTone) return applyTone(word, 0) + key
            return applyTone(word, nextTone)
        }

        val combined = word + key
        val currentTone = getCurrentTone(combined)
        if (currentTone != 0 && isVowelChar(key)) {
            return applyTone(combined, currentTone)
        }
        return combined
    }

    private fun applyVni(word: String, key: String): String {
        if (word.isEmpty()) return key

        if (key == "9") {
            val chars = word.map { it.toString() }.toMutableList()
            for (i in chars.indices.reversed()) {
                if (chars[i] == "d" || chars[i] == "D") {
                    chars[i] = matchCase("đ", chars[i])
                    return chars.joinToString("")
                }
                if (chars[i] == "đ" || chars[i] == "Đ") {
                    chars[i] = matchCase("d", chars[i])
                    return chars.joinToString("") + "9"
                }
            }
            return word + key
        }

        if (key == "6") {
            val chars = word.map { it.toString() }.toMutableList()
            for (i in chars.indices.reversed()) {
                val info = CHAR_TO_BASE_TONE[chars[i]] ?: continue
                when (info.base) {
                    "a" -> {
                        chars[i] = withTone("â", info.tone, info.upper)
                        val j = chars.joinToString("")
                        return applyTone(j, getCurrentTone(j))
                    }
                    "e" -> {
                        chars[i] = withTone("ê", info.tone, info.upper)
                        val j = chars.joinToString("")
                        return applyTone(j, getCurrentTone(j))
                    }
                    "o" -> {
                        chars[i] = withTone("ô", info.tone, info.upper)
                        val j = chars.joinToString("")
                        return applyTone(j, getCurrentTone(j))
                    }
                    "â", "ê", "ô" -> {
                        val plain = when (info.base) {
                            "â" -> "a"
                            "ê" -> "e"
                            else -> "o"
                        }
                        chars[i] = withTone(plain, info.tone, info.upper)
                        return chars.joinToString("") + "6"
                    }
                }
            }
            return word + key
        }

        if (key == "7") {
            tryApplyUoHorn(word)?.let { return it }
            val chars = word.map { it.toString() }.toMutableList()
            for (i in chars.indices.reversed()) {
                val info = CHAR_TO_BASE_TONE[chars[i]] ?: continue
                when (info.base) {
                    "u" -> { chars[i] = withTone("ư", info.tone, info.upper); return chars.joinToString("") }
                    "o" -> { chars[i] = withTone("ơ", info.tone, info.upper); return chars.joinToString("") }
                    "ư" -> { chars[i] = withTone("u", info.tone, info.upper); return chars.joinToString("") + "7" }
                    "ơ" -> { chars[i] = withTone("o", info.tone, info.upper); return chars.joinToString("") + "7" }
                }
            }
            return word + key
        }

        if (key == "8") {
            val res = transformLastMatchingVowel(word, setOf("a"), { "ă" }, PreserveUndo("ă", "8"))
            return if (res.changed) res.result else word + key
        }

        VNI_TONES[key]?.let { nextTone ->
            findVowelCluster(word) ?: return word + key
            val currentTone = getCurrentTone(word)
            if (nextTone == 0) {
                return if (currentTone != 0) applyTone(word, 0) else word + key
            }
            if (currentTone == nextTone) return applyTone(word, 0) + key
            return applyTone(word, nextTone)
        }

        return word + key
    }

    fun splitGraphemes(input: String): List<String> {
        if (input.isEmpty()) return emptyList()
        val it = BreakIterator.getCharacterInstance(Locale("vi", "VN"))
        it.setText(input)
        val out = mutableListOf<String>()
        var start = it.first()
        var end = it.next()
        while (end != BreakIterator.DONE) {
            out.add(input.substring(start, end))
            start = end
            end = it.next()
        }
        return out
    }

    private fun isCharUpper(ch: String): Boolean {
        val nfd = Normalizer.normalize(ch, Normalizer.Form.NFD)
        val base = nfd.firstOrNull()?.toString() ?: ch
        return base == base.uppercase(Locale.ROOT) && base != base.lowercase(Locale.ROOT)
    }

    private fun applyEde(word: String, key: String): String {
        val lower = key.lowercase(Locale.ROOT)
        if (word.isEmpty()) return key

        val graphemes = splitGraphemes(word)
        val last = graphemes.last()
        val lastNorm = Normalizer.normalize(last, Normalizer.Form.NFC)
        val lastLower = lastNorm.lowercase(Locale.ROOT)
        val upper = isCharUpper(last)
        val prefix = graphemes.dropLast(1).joinToString("")

        fun pick(lo: String, hi: String): String = if (upper) hi else lo

        // Double-tap consonants: bb->ƀ/Ƀ, cc->č/Č, dd->đ/Đ, nn->ñ/Ñ
        when (lower) {
            "b" -> {
                if (lastLower == "b") return prefix + pick("ƀ", "Ƀ")
                if (lastLower == "ƀ") return prefix + pick("b", "B") + key
            }
            "c" -> {
                if (lastLower == "c") return prefix + pick("č", "Č")
                if (lastLower == "č") return prefix + pick("c", "C") + key
            }
            "d" -> {
                if (lastLower == "d") return prefix + pick("đ", "Đ")
                if (lastLower == "đ") return prefix + pick("d", "D") + key
            }
            "n" -> {
                if (lastLower == "n") return prefix + pick("ñ", "Ñ")
                if (lastLower == "ñ") return prefix + pick("n", "N") + key
            }
            // Double-tap vowels: aa->â/Â, ee->ê/Ê, oo->ô/Ô, uu->ŭ/Ŭ (NOTE: ii stays ii!)
            "a" -> {
                if (lastLower == "a") return prefix + pick("â", "Â")
                if (lastLower == "â") return prefix + pick("a", "A") + key
            }
            "e" -> {
                if (lastLower == "e") return prefix + pick("ê", "Ê")
                if (lastLower == "ê") return prefix + pick("e", "E") + key
            }
            "o" -> {
                if (lastLower == "o") return prefix + pick("ô", "Ô")
                if (lastLower == "ô") return prefix + pick("o", "O") + key
            }
            "u" -> {
                if (lastLower == "u") return prefix + pick("u\u0306", "U\u0306")
                if (lastLower == "u\u0306") return prefix + pick("u", "U") + key
            }
            // O + W -> Ơ/ơ (plus helpful ư/ă/ĕ)
            "w" -> {
                if (lastLower == "o") return prefix + pick("ơ", "Ơ")
                if (lastLower == "ơ") return prefix + pick("o", "O") + key
                if (lastLower == "a") return prefix + pick("ă", "Ă")
                if (lastLower == "e") return prefix + pick("e\u0306", "E\u0306")
                if (lastLower == "u") return prefix + pick("ư", "Ư")
            }
            // + X breve combinations: ix->ĭ, ax->ă, ox->ŏ, ôx->ô̆, âx->â̆, ex->ĕ, êx->ê̆, ơx->ơ̆, ux->ŭ, ưx->ư̆, yx->y̆
            "x" -> {
                when (lastLower) {
                    "i" -> return prefix + pick("i\u0306", "I\u0306")
                    "i\u0306" -> return prefix + pick("i", "I") + key
                    "a" -> return prefix + pick("ă", "Ă")
                    "ă" -> return prefix + pick("a", "A") + key
                    "o" -> return prefix + pick("o\u0306", "O\u0306")
                    "o\u0306" -> return prefix + pick("o", "O") + key
                    "ô" -> return prefix + pick("ô\u0306", "Ô\u0306")
                    "ô\u0306" -> return prefix + pick("ô", "Ô") + key
                    "â" -> return prefix + pick("â\u0306", "Â\u0306")
                    "â\u0306" -> return prefix + pick("â", "Â") + key
                    "ê" -> return prefix + pick("ê\u0306", "Ê\u0306")
                    "ê\u0306" -> return prefix + pick("ê", "Ê") + key
                    "ơ" -> return prefix + pick("ơ\u0306", "Ơ\u0306")
                    "ơ\u0306" -> return prefix + pick("ơ", "Ơ") + key
                    "u" -> return prefix + pick("u\u0306", "U\u0306")
                    "u\u0306" -> return prefix + pick("u", "U") + key
                    "ư" -> return prefix + pick("ư\u0306", "Ư\u0306")
                    "ư\u0306" -> return prefix + pick("ư", "Ư") + key
                    "e" -> return prefix + pick("e\u0306", "E\u0306")
                    "e\u0306" -> return prefix + pick("e", "E") + key
                    "y" -> return prefix + pick("y\u0306", "Y\u0306")
                    "y\u0306" -> return prefix + pick("y", "Y") + key
                }
            }
        }
        return word + key
    }

    fun insertWithInputMode(
        text: String,
        caretStart: Int,
        caretEnd: Int,
        key: String,
        mode: InputMode
    ): EditResult {
        val safeStart = caretStart.coerceIn(0, text.length)
        val safeEnd = caretEnd.coerceIn(safeStart, text.length)
        val before = text.substring(0, safeStart)
        val after = text.substring(safeEnd)

        val isTransformable =
            (mode == InputMode.VI_TELEX && ALPHA_ONLY_REGEX.matches(key)) ||
                (mode == InputMode.VI_VNI && ALPHANUM_REGEX.matches(key)) ||
                (mode == InputMode.EDE && ALPHA_ONLY_REGEX.matches(key))

        if (!isTransformable) {
            return EditResult(before + key + after, before.length + key.length)
        }

        val (prefix, word) = extractCurrentWord(before)
        val nextWord = when (mode) {
            InputMode.VI_TELEX -> applyTelex(word, key)
            InputMode.VI_VNI -> applyVni(word, key)
            InputMode.EDE -> applyEde(word, key)
            InputMode.EN -> word + key
        }
        val nextBefore = prefix + nextWord
        return EditResult(nextBefore + after, nextBefore.length)
    }

    fun getActiveWord(textBefore: String): ActiveWord = extractCurrentWord(textBefore)

    fun replaceActiveWord(
        text: String,
        caretStart: Int,
        caretEnd: Int,
        replacement: String,
        appendSpace: Boolean = true
    ): EditResult {
        val safeStart = caretStart.coerceIn(0, text.length)
        val safeEnd = caretEnd.coerceIn(safeStart, text.length)
        val before = text.substring(0, safeStart)
        val after = text.substring(safeEnd)
        val (prefix, _) = extractCurrentWord(before)
        val needsSpace = appendSpace && (after.isEmpty() || !LEADING_SPACE_REGEX.containsMatchIn(after))
        val inserted = if (needsSpace) "$replacement " else replacement
        val nextBefore = prefix + inserted
        return EditResult(nextBefore + after, nextBefore.length)
    }

    val SYMBOL_POPUP_MAP: Map<String, List<String>> = mapOf(
        // Digits & fractions/superscripts
        "1" to listOf("¹", "½", "⅓", "¼", "⅛"),
        "2" to listOf("²", "⅔", "⅖"),
        "3" to listOf("³", "¾", "⅗", "⅜"),
        "4" to listOf("⁴", "⅘"),
        "5" to listOf("⁵", "⅝"),
        "6" to listOf("⁶"),
        "7" to listOf("⁷", "⅞"),
        "8" to listOf("⁸", "∞"),
        "9" to listOf("⁹"),
        "0" to listOf("⁰", "°", "ø", "∅"),
        // Core punctuation
        "." to listOf(",", "!", "?", "…", ":", ";", "—", "–", "·", "•", "¿", "¡"),
        "," to listOf(".", "?", "!", ";", ":", "…", "‚", "„", "·"),
        "?" to listOf("¿", "؟", "‽", "!", "…"),
        "!" to listOf("¡", "‼", "⁉", "?", "…"),
        ":" to listOf(";", "…", "—", "·", "∶"),
        ";" to listOf(":", ",", "…", "—"),
        // Quotes & apostrophes
        "\"" to listOf("“", "”", "„", "«", "»", "‟", "′", "″"),
        "'" to listOf("‘", "’", "‚", "‹", "›", "′", "`"),
        "`" to listOf("´", "‘", "’", "'", "^", "~"),
        // Dashes, slashes & bars
        "-" to listOf("–", "—", "_", "·", "•", "±", "~"),
        "_" to listOf("-", "–", "—", "‾"),
        "/" to listOf("\\", "|", "¦", "÷", "⁄"),
        "\\" to listOf("/", "|", "¦"),
        "|" to listOf("¦", "‖", "/", "\\"),
        // Brackets & arrows
        "(" to listOf("[", "{", "<", "⟨", "«"),
        ")" to listOf("]", "}", ">", "⟩", "»"),
        "[" to listOf("(", "{", "⟨", "「", "『"),
        "]" to listOf(")", "}", "⟩", "」", "』"),
        "{" to listOf("(", "[", "⟨", "〈"),
        "}" to listOf(")", "]", "⟩", "〉"),
        "<" to listOf("≤", "«", "‹", "⟨", "←", "⇐"),
        ">" to listOf("≥", "»", "›", "⟩", "→", "⇒"),
        // Math, currency & special symbols
        "+" to listOf("±", "∓", "×", "÷", "∑", "√"),
        "=" to listOf("≠", "≈", "≡", "≤", "≥", "±", "∞"),
        "*" to listOf("×", "·", "•", "†", "‡", "★", "☆"),
        "%" to listOf("‰", "‱", "°", "℃", "℉"),
        "&" to listOf("§", "¶", "†", "‡"),
        "#" to listOf("№", "§", "¶", "♪", "♫"),
        "@" to listOf("©", "®", "™", "℠"),
        "₫" to listOf("$", "€", "£", "¥", "¢", "₹", "₩", "₿"),
        "$" to listOf("₫", "€", "£", "¥", "¢", "₹", "₩", "₿"),
        "€" to listOf("₫", "$", "£", "¥", "¢"),
        "£" to listOf("₫", "$", "€", "¥", "¢"),
        "¢" to listOf("₫", "$", "€", "£", "¥"),
        "~" to listOf("≈", "≃", "∼", "±", "-"),
        "^" to listOf("↑", "↓", "←", "→", "↕", "↔", "°"),
        "•" to listOf("·", "◦", "▪", "▫", "●", "○", "★", "♦"),
        "°" to listOf("℃", "℉", "′", "″", "‰"),
        "÷" to listOf("/", "∶", "±", "×"),
        "×" to listOf("*", "·", "±", "÷"),
        "√" to listOf("∛", "∜", "∑", "π", "Δ"),
        "π" to listOf("Ω", "μ", "α", "β", "θ", "Δ", "∑"),
        "Δ" to listOf("π", "Ω", "λ", "σ", "α", "β"),
        "¶" to listOf("§", "†", "‡", "©", "®"),
        "©" to listOf("®", "™", "℠", "§"),
        "®" to listOf("©", "™", "℠"),
        "™" to listOf("©", "®", "℠"),
        "✓" to listOf("✔", "✕", "✖", "✗", "✘", "☑", "☒")
    )

    val LONG_PRESS_MAP_EDE: Map<String, List<String>> = SYMBOL_POPUP_MAP + mapOf(
        "a" to listOf("ă", "â", "â\u0306", "ǎ", "â\u030c", "ā", "ä"),
        "e" to listOf("e\u0306", "ê", "ê\u0306", "ě", "ê\u030c", "ē", "ë"),
        "i" to listOf("i\u0306", "î", "î\u0306", "ǐ", "ī", "ï"),
        "o" to listOf("o\u0306", "ô", "ô\u0306", "ơ", "ơ\u0306", "ǒ", "ô\u030c", "ō"),
        "u" to listOf("u\u0306", "ư", "ư\u0306", "û", "û\u0306", "ǔ", "ư\u030c", "ū"),
        "y" to listOf("y\u0306", "ŷ", "ŷ\u0306", "ȳ", "ÿ"),
        "b" to listOf("ƀ"),
        "c" to listOf("č"),
        "d" to listOf("đ"),
        "n" to listOf("ñ"),
        "q" to listOf("1"),
        "w" to listOf("2"),
        "r" to listOf("4"),
        "t" to listOf("5"),
        "p" to listOf("0")
    )

    val LONG_PRESS_MAP: Map<String, List<String>> = SYMBOL_POPUP_MAP + mapOf(
        "a" to listOf("â", "â\u0306", "ă", "á", "à", "ả", "ã", "ạ"),
        "e" to listOf("ê", "ê\u0306", "e\u0306", "é", "è", "ẻ", "ẽ", "ẹ"),
        "i" to listOf("i\u0306", "í", "ì", "ỉ", "ĩ", "ị"),
        "o" to listOf("ô", "ô\u0306", "o\u0306", "ơ", "ơ\u0306", "ó", "ò", "ỏ", "õ", "ọ"),
        "u" to listOf("u\u0306", "ư", "ư\u0306", "ú", "ù", "ủ", "ũ", "ụ"),
        "y" to listOf("y\u0306", "ý", "ỳ", "ỷ", "ỹ", "ỵ"),
        "b" to listOf("ƀ"),
        "c" to listOf("č"),
        "d" to listOf("đ"),
        "n" to listOf("ñ"),
        "q" to listOf("1"),
        "w" to listOf("2"),
        "r" to listOf("4"),
        "t" to listOf("5"),
        "p" to listOf("0")
    )

    fun getPhraseDeleteStart(beforeCaret: String): Int {
        if (beforeCaret.isEmpty()) return 0
        var end = beforeCaret.length
        while (end > 0 && (beforeCaret[end - 1] == ' ' || beforeCaret[end - 1] == '\t')) {
            end--
        }
        if (end == 0) return 0
        val delims = ".,;:!?\n—–"
        if (beforeCaret[end - 1] in delims) {
            while (end > 0 && (beforeCaret[end - 1] in delims || beforeCaret[end - 1] == ' ')) {
                end--
            }
            return end
        }
        var words = 0
        var inWord = false
        for (i in end - 1 downTo 0) {
            val ch = beforeCaret[i]
            if (ch in delims) return i + 1
            val isSpace = ch == ' ' || ch == '\t'
            if (!isSpace) {
                inWord = true
            } else if (inWord) {
                words++
                inWord = false
                if (words >= 3) return i + 1
            }
        }
        return 0
    }

    val EDE_QUICK_CHARS: List<String> = listOf(
        "ƀ", "č", "đ", "ñ", "ă", "â", "â\u0306", "ê", "e\u0306", "ê\u0306",
        "i\u0306", "ô", "o\u0306", "ô\u0306", "ơ", "ơ\u0306", "ư", "u\u0306", "ư\u0306", "y\u0306"
    )
}
