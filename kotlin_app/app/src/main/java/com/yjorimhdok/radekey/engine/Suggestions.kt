package com.yjorimhdok.radekey.engine

import com.yjorimhdok.radekey.model.InputMode
import java.text.Normalizer
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

/**
 * 1:1 port of src/utils/suggestions.ts
 */
object Suggestions {

    private val VI_WORDS = listOf(
        "xin", "chào", "bạn", "cảm", "ơn", "rất", "nhiều", "nhé", "nha", "vâng", "được", "không",
        "có", "mình", "tôi", "anh", "chị", "em", "hôm", "nay", "ngày", "mai", "qua", "đang",
        "làm", "gì", "thế", "nào", "vậy", "đây", "đó", "kia", "ở", "đâu", "về", "đi", "lại",
        "rồi", "chưa", "vừa", "mới", "cũng", "rất", "lắm", "quá", "thật", "tuyệt", "vời", "tốt",
        "đẹp", "hay", "vui", "buồn", "khỏe", "bình", "an", "hạnh", "phúc", "yêu", "thương",
        "bàn", "phím", "android", "điện", "thoại", "màn", "hình", "ứng", "dụng", "nhắn", "tin",
        "ghi", "chú", "tìm", "kiếm", "cài", "đặt", "giao", "diện", "chế", "độ", "một", "tay",
        "tiếng", "việt", "êđê", "tây", "nguyên", "buôn", "ma", "thuột", "cà", "phê", "sáng",
        "trưa", "chiều", "tối", "đêm", "ăn", "cơm", "uống", "nước", "ngủ", "ngon", "chúc",
        "công", "việc", "học", "tập", "gia", "đình", "bạn", "bè", "thời", "gian", "nhanh",
        "chậm", "nhỏ", "lớn", "mở", "đóng", "gửi", "nhận", "xem", "nghe", "nói", "viết", "gõ",
        "chữ", "dấu", "vuốt", "chạm", "rung", "âm", "thanh", "màu", "sắc", "bộ", "nhớ", "tạm",
        "sao", "chép", "dán", "xóa", "thêm", "lưu", "xong", "tiếp", "theo", "trước", "sau",
        "hẹn", "gặp", "cần", "muốn", "thích", "biết", "hiểu", "nhớ", "quên", "đúng", "sai"
    )

    private val VI_NEXT_MAP = mapOf(
        "xin" to listOf("chào", "lỗi", "phép"),
        "chào" to listOf("bạn", "buổi", "mọi"),
        "cảm" to listOf("ơn", "thấy", "giác"),
        "ơn" to listOf("bạn", "rất", "nhiều"),
        "rất" to listOf("nhiều", "vui", "tốt"),
        "hôm" to listOf("nay", "qua", "kia"),
        "bàn" to listOf("phím", "làm", "ghế"),
        "phím" to listOf("android", "gõ", "số"),
        "tiếng" to listOf("việt", "êđê", "anh"),
        "buôn" to listOf("ma", "làng", "bán"),
        "ma" to listOf("thuột", "mới"),
        "cà" to listOf("phê", "chua", "rốt"),
        "chúc" to listOf("bạn", "mừng", "ngủ"),
        "ngủ" to listOf("ngon", "sớm", "chưa"),
        "tìm" to listOf("kiếm", "hiểu", "thấy"),
        "cài" to listOf("đặt", "lại", "mới"),
        "giao" to listOf("diện", "hàng", "lưu"),
        "ghi" to listOf("chú", "nhớ", "lại")
    )

    private val EDE_WORDS = listOf(
        "hě", "mơak", "klei", "êđê", "aê", "adêh", "amĭ", "ama", "anăn", "anei", "bĭ", "ƀăng",
        "ƀu", "čơh", "čĭ", "čŭ", "đưm", "đăm", "găp", "hơĭ", "kăp", "kâo", "kơ", "kăn", "mơng",
        "mơ̆", "mñĭ", "nŭ", "ñu", "pô", "srăng", "tĭ", "tŭ", "wal", "yơh", "dĭ", "đơ̆ng",
        "rơ̆ng", "krĭng", "buôn", "prông", "jăk", "kơjăp", "sĭt", "čơ̆", "gĭt", "mơ̆ng"
    )

    private val EDE_NEXT_MAP = mapOf(
        "klei" to listOf("êđê", "mơak", "hơĭ"),
        "kâo" to listOf("mơak", "sĭt", "srăng"),
        "hě" to listOf("aê", "amĭ", "ñu"),
        "jăk" to listOf("mơak", "kơjăp", "yơh")
    )

    private val EN_WORDS = listOf(
        "hello", "thanks", "thank", "good", "great", "nice", "morning", "night", "today",
        "tomorrow", "android", "keyboard", "typing", "message", "notes", "search", "theme",
        "dark", "light", "sound", "haptic", "swipe", "glide", "language", "vietnamese",
        "rade", "coffee", "please", "sorry", "yes", "sure", "awesome", "ready", "quick",
        "brown", "fox", "jumps", "over", "lazy", "dog", "hello", "world", "send", "copy",
        "paste", "clear", "settings", "height", "border", "popup", "emoji", "clipboard"
    )

    private val EN_NEXT_MAP = mapOf(
        "thank" to listOf("you", "so", "god"),
        "good" to listOf("morning", "night", "idea"),
        "android" to listOf("keyboard", "theme", "phone"),
        "hello" to listOf("world", "there", "friend")
    )

    private val COMBINING_REGEX = Regex("[\\u0300-\\u036f]")

    private fun stripDiacritics(input: String): String =
        Normalizer.normalize(input.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(COMBINING_REGEX, "")
            .replace("đ", "d")
            .replace("ƀ", "b")
            .replace("č", "c")
            .replace("ñ", "n")

    fun getSuggestions(activeWord: String, prevWord: String, mode: InputMode): List<String> {
        val dict = when (mode) {
            InputMode.EDE -> EDE_WORDS
            InputMode.EN -> EN_WORDS
            else -> VI_WORDS
        }
        val nextMap = when (mode) {
            InputMode.EDE -> EDE_NEXT_MAP
            InputMode.EN -> EN_NEXT_MAP
            else -> VI_NEXT_MAP
        }

        if (activeWord.isEmpty()) {
            val prevKey = prevWord.lowercase(Locale.ROOT)
            nextMap[prevKey]?.let { return it.take(3) }
            return when (mode) {
                InputMode.EDE -> listOf("Klei", "Mơak", "Jăk")
                InputMode.EN -> listOf("Hello", "Thanks", "Android")
                else -> listOf("Xin chào", "Cảm ơn", "Rất vui")
            }
        }

        val normalized = stripDiacritics(activeWord)
        val exact = mutableListOf<String>()
        val prefix = mutableListOf<String>()

        for (word in dict) {
            val normWord = stripDiacritics(word)
            if (normWord == normalized && word.lowercase(Locale.ROOT) != activeWord.lowercase(Locale.ROOT)) {
                exact.add(word)
            } else if (normWord.startsWith(normalized) && normWord != normalized) {
                prefix.add(word)
            }
        }

        val firstChar = activeWord.first().toString()
        val isCap = firstChar == firstChar.uppercase(Locale.ROOT) &&
            firstChar != firstChar.lowercase(Locale.ROOT)

        val combined = (exact + prefix).distinct().take(3)
        if (combined.isNotEmpty()) {
            return combined.map { w ->
                if (isCap) w.replaceFirstChar { it.uppercase(Locale.ROOT) } else w
            }
        }
        return listOf(activeWord)
    }

    fun matchGlideWord(keySequence: List<String>, mode: InputMode): String? {
        if (keySequence.size < 2) return null
        val seq = keySequence.joinToString("").lowercase(Locale.ROOT)
        val first = seq.first()
        val last = seq.last()
        val seqSet = seq.toSet()

        val dict = when (mode) {
            InputMode.EDE -> EDE_WORDS
            InputMode.EN -> EN_WORDS
            else -> VI_WORDS
        }

        var bestWord: String? = null
        var bestScore = Double.NEGATIVE_INFINITY

        for (word in dict) {
            val plain = stripDiacritics(word)
            if (plain.length < 2 || plain.first() != first) continue

            var score = 0.0
            if (plain.last() == last) score += 4.0
            else if (seq.takeLast(2).contains(plain.last())) score += 2.0

            var idx = 0
            var matched = 0.0
            for (ch in plain) {
                val found = seq.indexOf(ch, idx)
                if (found != -1) {
                    matched += 1.0
                    idx = found + 1
                } else if (ch in seqSet) {
                    matched += 0.4
                }
            }

            val coverage = matched / plain.length.toDouble()
            if (coverage < 0.65) continue

            score += coverage * 8.0 - abs(plain.length - min(seq.length, plain.length + 2)) * 0.4
            if (score > bestScore) {
                bestScore = score
                bestWord = word
            }
        }

        return bestWord
    }
}
