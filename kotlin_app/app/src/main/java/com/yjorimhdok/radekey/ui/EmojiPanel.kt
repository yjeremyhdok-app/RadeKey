package com.yjorimhdok.radekey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yjorimhdok.radekey.engine.TypingEngine
import com.yjorimhdok.radekey.ime.ImeSystemHelper
import com.yjorimhdok.radekey.model.InputMode
import com.yjorimhdok.radekey.model.KeyboardThemeTokens
import java.text.Normalizer
import java.util.Locale

private data class EmojiEntry(
    val emoji: String,
    val keywords: String
)

private data class EmojiSection(
    val id: String,
    val title: String,
    val items: List<EmojiEntry>
)

private val EMOJI_SECTIONS = listOf(
    EmojiSection(
        "faces", "Cảm xúc",
        listOf(
            EmojiEntry("😀", "cuoi vui happy smile grin"),
            EmojiEntry("😃", "cuoi vui tuoi happy big smile"),
            EmojiEntry("😄", "cuoi hihi vui joy laugh"),
            EmojiEntry("😁", "cuoi nhe rang grin beam"),
            EmojiEntry("😆", "cuoi lon haha laugh"),
            EmojiEntry("😅", "cuoi guong ngai sweat smile"),
            EmojiEntry("🤣", "cuoi lan lon rofl haha"),
            EmojiEntry("😂", "cuoi ra nuoc mat lol haha"),
            EmojiEntry("🙂", "nhe nhang mim cuoi slightly smile"),
            EmojiEntry("🙃", "nguoc doi vui upside down"),
            EmojiEntry("😉", "nhay mat wink flirt"),
            EmojiEntry("😊", "hanh phuc ngai blush happy"),
            EmojiEntry("😇", "thien than angel innocent"),
            EmojiEntry("🥰", "yeu thuong tim love hearts"),
            EmojiEntry("😍", "me yeu thich heart eyes love"),
            EmojiEntry("🤩", "nguong mo tuyet voi star eyes wow"),
            EmojiEntry("😘", "hon kiss love"),
            EmojiEntry("😗", "hon kiss"),
            EmojiEntry("😚", "hon ma kiss blush"),
            EmojiEntry("😋", "ngon them yum delicious food"),
            EmojiEntry("😛", "le luoi dua tongue playful"),
            EmojiEntry("😜", "nhay mat le luoi crazy wink"),
            EmojiEntry("🤪", "hai huoc dien goofy crazy"),
            EmojiEntry("😝", "le luoi haha playful"),
            EmojiEntry("🤑", "tien giau money rich"),
            EmojiEntry("🤗", "om hug warm"),
            EmojiEntry("🤭", "che mieng cuoi giggle oops"),
            EmojiEntry("🤫", "suyt im lang quiet shh"),
            EmojiEntry("🤔", "suy nghi hoi think hmm"),
            EmojiEntry("🤐", "im lang khoa mieng secret zipper"),
            EmojiEntry("😐", "binh thuong mat do neutral"),
            EmojiEntry("😑", "chan vo cam expressionless"),
            EmojiEntry("😶", "im lang khong noi silent"),
            EmojiEntry("😏", "cuoi de tu tin smirk"),
            EmojiEntry("😒", "chan khong vui unamused"),
            EmojiEntry("🙄", "dao mat ngao ngan eye roll"),
            EmojiEntry("😬", "nhe rang boi roi grimace awkward"),
            EmojiEntry("😮‍💨", "tho phao met sigh relief"),
            EmojiEntry("😌", "yen binh nhe nhom relieved calm"),
            EmojiEntry("😔", "buon tram tu sad pensive"),
            EmojiEntry("😪", "buon ngu met sleepy"),
            EmojiEntry("🤤", "them ngon drool yummy"),
            EmojiEntry("😴", "ngu ngon sleep zzz night"),
            EmojiEntry("🥹", "xuc dong rung rung teary touched"),
            EmojiEntry("😭", "khoc lon buon cry sob"),
            EmojiEntry("😢", "khoc buon nuoc mat sad tear"),
            EmojiEntry("😤", "tuc gian hang huc angry puff"),
            EmojiEntry("😠", "gian tuc angry mad"),
            EmojiEntry("😡", "noi nong rat gian rage furious"),
            EmojiEntry("😱", "so hai bat ngo scream shock"),
            EmojiEntry("🤯", "soc no nao mind blown"),
            EmojiEntry("🥵", "nong hot sweat"),
            EmojiEntry("🥶", "lanh dong bang cold freeze"),
            EmojiEntry("😷", "khau trang benh om mask sick"),
            EmojiEntry("🤒", "sot om benh fever sick"),
            EmojiEntry("😎", "ngau kinh mat cool sunglasses"),
            EmojiEntry("🤓", "thong minh kinh can nerd smart"),
            EmojiEntry("🥳", "tiec chuc mung sinh nhat party celebrate")
        )
    ),
    EmojiSection(
        "hands", "Cử chỉ",
        listOf(
            EmojiEntry("👋", "chao tam biet vay tay wave hello bye"),
            EmojiEntry("🤚", "gio tay stop hand"),
            EmojiEntry("🖐️", "ban tay high five hand"),
            EmojiEntry("✋", "dung stop palm"),
            EmojiEntry("👌", "ok duoc tuyet okay"),
            EmojiEntry("🤏", "chut xiu it pinch tiny"),
            EmojiEntry("✌️", "chao chien thang hai peace victory"),
            EmojiEntry("🤞", "chuc may man hy vong crossed fingers luck"),
            EmojiEntry("🫰", "tha tim tay yeu finger heart love"),
            EmojiEntry("🤟", "yeu ban love you rock"),
            EmojiEntry("🤘", "rock ngau cool"),
            EmojiEntry("🤙", "goi nha aloha call shaka"),
            EmojiEntry("👈", "chi trai left point"),
            EmojiEntry("👉", "chi phai right point"),
            EmojiEntry("👆", "chi len up point"),
            EmojiEntry("👇", "chi xuong down point"),
            EmojiEntry("👍", "thich tot dong y like thumbs up good"),
            EmojiEntry("👎", "khong thich te dislike thumbs down bad"),
            EmojiEntry("✊", "nam dam co len fist power"),
            EmojiEntry("👊", "dam cuong punch bump"),
            EmojiEntry("👏", "vo tay chuc mung clap bravo"),
            EmojiEntry("🙌", "hoan ho tuyet voi hooray hands"),
            EmojiEntry("🫶", "trai tim tay yeu heart hands love"),
            EmojiEntry("👐", "mo tay open hands"),
            EmojiEntry("🤲", "cau nguyen xin palms up"),
            EmojiEntry("🤝", "bat tay hop tac handshake agree"),
            EmojiEntry("🙏", "cam on xin loi cau nguyen pray thanks please"),
            EmojiEntry("✍️", "viet ghi chep write pen"),
            EmojiEntry("💪", "manh me co bap co len strong muscle"),
            EmojiEntry("☝️", "mot luu y one up"),
            EmojiEntry("🫵", "chi ban point you")
        )
    ),
    EmojiSection(
        "hearts", "Trái tim & Hoa",
        listOf(
            EmojiEntry("❤️", "tim do yeu thuong red heart love"),
            EmojiEntry("🧡", "tim cam orange heart"),
            EmojiEntry("💛", "tim vang yellow heart"),
            EmojiEntry("💚", "tim xanh la green heart"),
            EmojiEntry("💙", "tim xanh duong blue heart"),
            EmojiEntry("💜", "tim tim purple heart"),
            EmojiEntry("🤎", "tim nau brown heart"),
            EmojiEntry("🖤", "tim den black heart"),
            EmojiEntry("🤍", "tim trang white heart"),
            EmojiEntry("🩷", "tim hong pink heart"),
            EmojiEntry("🩵", "tim xanh nhat light blue heart"),
            EmojiEntry("💕", "hai trai tim yeu two hearts love"),
            EmojiEntry("💞", "tim xoay yeu revolving hearts"),
            EmojiEntry("💓", "tim dap beating heart"),
            EmojiEntry("💗", "tim lon growing heart"),
            EmojiEntry("💖", "tim lap lanh sparkling heart"),
            EmojiEntry("💘", "mui ten tim cupid love"),
            EmojiEntry("💝", "qua tang tim gift heart"),
            EmojiEntry("❣️", "tim cham than love"),
            EmojiEntry("💔", "tim vo buon broken heart sad"),
            EmojiEntry("❤️‍🔥", "tim chay dam me heart on fire"),
            EmojiEntry("❤️‍🩹", "chua lanh tim mending heart"),
            EmojiEntry("💌", "thu tinh love letter"),
            EmojiEntry("💐", "bo hoa chuc mung bouquet flowers"),
            EmojiEntry("🌹", "hoa hong rose flower"),
            EmojiEntry("🌷", "hoa tulip flower"),
            EmojiEntry("🌸", "hoa anh dao sakura flower"),
            EmojiEntry("🌻", "hoa huong duong sunflower"),
            EmojiEntry("🌺", "hoa dam but hibiscus"),
            EmojiEntry("🍀", "co bon la may man clover luck")
        )
    ),
    EmojiSection(
        "life", "Đời sống & Thiên nhiên",
        listOf(
            EmojiEntry("☕", "ca phe coffee sang morning"),
            EmojiEntry("🍵", "tra tea nong"),
            EmojiEntry("🧋", "tra sua boba bubble tea"),
            EmojiEntry("🥤", "nuoc ngot cup drink"),
            EmojiEntry("🍺", "bia chuc mung beer cheers"),
            EmojiEntry("🍜", "pho bun mi ramen noodles food"),
            EmojiEntry("🍚", "com an rice meal food"),
            EmojiEntry("🥖", "banh mi bread food"),
            EmojiEntry("🍰", "banh kem sinh nhat cake dessert"),
            EmojiEntry("🍉", "dua hau trai cay watermelon fruit"),
            EmojiEntry("🥭", "xoai trai cay mango fruit"),
            EmojiEntry("🔥", "lua chay hot fire lit"),
            EmojiEntry("✨", "lap lanh dep sparkles magic"),
            EmojiEntry("🎉", "chuc mung phao giay party celebrate"),
            EmojiEntry("💯", "tram diem tuyet doi 100 perfect"),
            EmojiEntry("⭐", "ngoi sao star"),
            EmojiEntry("☀️", "nang mat troi sang sun morning"),
            EmojiEntry("🌙", "trang dem ngu ngon moon night"),
            EmojiEntry("🌧️", "mua troi mua rain cloud"),
            EmojiEntry("🌈", "cau vong rainbow"),
            EmojiEntry("⛰️", "nui tay nguyen mountain hill"),
            EmojiEntry("🌳", "cay rung thien nhien tree forest"),
            EmojiEntry("🌊", "bien song ocean wave"),
            EmojiEntry("🏠", "nha dai home house"),
            EmojiEntry("🛵", "xe may scooter motorbike"),
            EmojiEntry("✈️", "may bay du lich airplane travel"),
            EmojiEntry("🎵", "am nhac bai hat music song"),
            EmojiEntry("🎸", "dan guitar nhac"),
            EmojiEntry("📷", "may anh chup hinh camera photo"),
            EmojiEntry("📱", "dien thoai phone mobile"),
            EmojiEntry("💻", "may tinh laptop computer"),
            EmojiEntry("🎮", "choi game controller"),
            EmojiEntry("💡", "y tuong den idea light"),
            EmojiEntry("📌", "ghim quan trong pin note")
        )
    )
)

private val MINI_ROW_1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
private val MINI_ROW_2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
private val MINI_ROW_3 = listOf("z", "x", "c", "v", "b", "n", "m")

private fun normalizeQuery(input: String): String {
    val nfd = Normalizer.normalize(input, Normalizer.Form.NFD)
    return nfd
        .replace(Regex("[\\u0300-\\u036f]"), "")
        .replace('đ', 'd')
        .replace('Đ', 'D')
        .lowercase(Locale.ROOT)
        .trim()
}

/**
 * Vertically scrolling Emoji panel with Recently Used section and inline keyword search keyboard
 * (works identically both inside MainActivity and inside real Android RadeKeyImeService).
 */
@Composable
fun EmojiPanel(
    theme: KeyboardThemeTokens,
    heightDp: Dp,
    onSelect: (String) -> Unit,
    onBackspace: () -> Unit,
    onBack: () -> Unit,
    searchPlaceholder: String = "Tìm emoji (vd: cười, tim, cà phê...)",
    recentTitle: String = "Gần đây",
    noResultsText: String = "Không tìm thấy emoji phù hợp"
) {
    val context = LocalContext.current
    val prefs = remember { ImeSystemHelper.prefs(context) }
    var recentList by remember { mutableStateOf(ImeSystemHelper.loadRecentEmojis(prefs)) }
    var query by remember { mutableStateOf("") }
    var searchMode by remember { mutableStateOf(false) }
    var useViTelex by remember { mutableStateOf(true) }

    fun appendSearchChar(ch: String) {
        query = if (useViTelex) {
            TypingEngine.insertWithInputMode(query, query.length, query.length, ch, InputMode.VI_TELEX).text
        } else {
            query + ch
        }
    }

    fun backspaceSearch() {
        if (query.isEmpty()) return
        query = TypingEngine.splitGraphemes(query).dropLast(1).joinToString("")
    }

    val allEntries = remember {
        val seen = HashSet<String>()
        buildList {
            EMOJI_SECTIONS.forEach { sec ->
                sec.items.forEach { entry ->
                    if (seen.add(entry.emoji)) add(entry)
                }
            }
        }
    }

    val searchResults = remember(query, allEntries) {
        val q = normalizeQuery(query)
        if (q.isEmpty()) null
        else {
            val tokens = q.split(Regex("\\s+")).filter { it.isNotEmpty() }
            allEntries.filter { entry ->
                val hay = normalizeQuery("${entry.keywords} ${entry.emoji}")
                tokens.all { hay.contains(it) }
            }
        }
    }

    fun pickEmoji(emoji: String) {
        val next = (listOf(emoji) + recentList.filter { it != emoji }).take(28)
        recentList = next
        ImeSystemHelper.saveRecentEmojis(prefs, next)
        onSelect(emoji)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .background(theme.boardBg)
    ) {
        // Search bar row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(theme.toolbarBg)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.fnKeyBg)
                    .clickable {
                        if (searchMode) {
                            searchMode = false
                        } else {
                            onBack()
                        }
                    }
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = theme.fnKeyText,
                    modifier = Modifier.size(16.dp)
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.keyBg)
                    .then(
                        if (searchMode) Modifier.border(1.dp, theme.accentBg, RoundedCornerShape(8.dp))
                        else Modifier
                    )
                    .clickable { searchMode = true }
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = theme.keyText.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (query.isEmpty()) searchPlaceholder else query,
                    fontSize = 12.sp,
                    color = if (query.isEmpty()) theme.keyText.copy(alpha = 0.55f) else theme.keyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (useViTelex) theme.accentBg else theme.fnKeyBg)
                        .clickable { useViTelex = !useViTelex }
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (useViTelex) "VI" else "EN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (useViTelex) theme.accentText else theme.keyHintText
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Xóa tìm kiếm",
                        tint = theme.keyHintText,
                        modifier = Modifier
                            .size(15.dp)
                            .clickable { query = "" }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(width = 40.dp, height = 36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.fnKeyBg)
                    .clickable { onBackspace() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = "Xóa",
                    tint = theme.fnKeyText,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        HorizontalDivider(color = theme.divider, thickness = 1.dp)

        if (searchMode) {
            // Matching results horizontal strip directly above inline search keyboard
            val matches = searchResults ?: (if (recentList.isNotEmpty()) {
                recentList.map { EmojiEntry(it, "") }
            } else allEntries.take(24))

            if (matches.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = noResultsText,
                        fontSize = 12.sp,
                        color = theme.keyHintText
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    matches.forEach { entry ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { pickEmoji(entry.emoji) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(entry.emoji, fontSize = 24.sp)
                        }
                    }
                }
            }
            HorizontalDivider(color = theme.divider, thickness = 1.dp)

            // Compact inline QWERTY keyboard with Vietnamese Telex composition
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    MINI_ROW_1.forEach { ch ->
                        MiniSearchKey(ch, theme, Modifier.weight(1f)) { appendSearchChar(ch) }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    MINI_ROW_2.forEach { ch ->
                        MiniSearchKey(ch, theme, Modifier.weight(1f)) { appendSearchChar(ch) }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    MINI_ROW_3.forEach { ch ->
                        MiniSearchKey(ch, theme, Modifier.weight(1f)) { appendSearchChar(ch) }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.25f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(theme.fnKeyBg)
                            .clickable { backspaceSearch() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = "Xóa chữ tìm",
                            tint = theme.fnKeyText,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(0.95f)
                            .height(32.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(theme.fnKeyBg)
                            .clickable { searchMode = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Ẩn phím", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = theme.fnKeyText)
                    }
                    Box(
                        modifier = Modifier
                            .weight(2.4f)
                            .height(32.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(theme.spaceBg)
                            .border(1.dp, theme.keyBorder, RoundedCornerShape(7.dp))
                            .clickable { query += " " },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (useViTelex) "Dấu cách · Tiếng Việt" else "Space · EN",
                            fontSize = 11.sp,
                            color = theme.keyHintText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.95f)
                            .height(32.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(theme.accentBg)
                            .clickable { searchMode = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Xong", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = theme.accentText)
                    }
                }
            }
        } else {
            // Vertical scroll view without horizontal category chip bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (searchResults != null) {
                    if (searchResults.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(noResultsText, fontSize = 12.sp, color = theme.keyHintText)
                        }
                    } else {
                        EmojiRowsGrid(searchResults.map { it.emoji }) { pickEmoji(it) }
                    }
                } else {
                    if (recentList.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = recentTitle.uppercase(Locale.ROOT),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = theme.keyHintText,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            EmojiRowsGrid(recentList) { pickEmoji(it) }
                        }
                    }

                    EMOJI_SECTIONS.forEach { section ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = section.title.uppercase(Locale.ROOT),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = theme.keyHintText,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            EmojiRowsGrid(section.items.map { it.emoji }) { pickEmoji(it) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmojiRowsGrid(
    items: List<String>,
    columns: Int = 7,
    onPick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        items.chunked(columns).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                rowItems.forEach { emoji ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onPick(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 22.sp)
                    }
                }
                repeat(columns - rowItems.size) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MiniSearchKey(
    label: String,
    theme: KeyboardThemeTokens,
    modifier: Modifier,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val latestOnClick by rememberUpdatedState(onClick)
    Box(
        modifier = modifier
            .height(36.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    try {
                        waitForUpOrCancellation()
                    } finally {
                        pressed = false
                    }
                    latestOnClick()
                }
            }
            .clip(RoundedCornerShape(7.dp))
            .background(if (pressed) theme.keyActiveBg else theme.keyBg)
            .border(1.dp, theme.keyBorder, RoundedCornerShape(7.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 14.sp, color = theme.keyText)
    }
}
