package com.yjorimhdok.radekey.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yjorimhdok.radekey.model.KeyboardThemeTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private data class LangOpt(val id: String, val label: String)

private val LANG_OPTIONS = listOf(
    LangOpt("vi", "Tiếng Việt"),
    LangOpt("ede", "Tiếng Êđê"),
    LangOpt("en", "English")
)

/**
 * 1:1 port of src/components/TranslatePanel.tsx
 * Calls configured backend POST /api/translate endpoint.
 */
@Composable
fun TranslatePanel(
    theme: KeyboardThemeTokens,
    heightDp: Dp,
    initialText: String,
    apiBaseUrl: String,
    onInsert: (String) -> Unit,
    onBack: () -> Unit
) {
    var fromLang by remember { mutableStateOf("vi") }
    var toLang by remember { mutableStateOf("ede") }
    var source by remember { mutableStateOf(initialText) }
    var result by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun swap() {
        val oldFrom = fromLang
        fromLang = toLang
        toLang = oldFrom
        if (result.isNotEmpty()) {
            source = result
            result = ""
        }
        error = null
    }

    fun translate() {
        val trimmed = source.trim()
        if (trimmed.isEmpty()) {
            error = "Hãy nhập câu cần dịch trước."
            return
        }
        loading = true
        error = null
        scope.launch {
            try {
                val (ok, bodyText) = withContext(Dispatchers.IO) {
                    val conn = (URL("$apiBaseUrl/api/translate").openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        setRequestProperty("Content-Type", "application/json")
                        doOutput = true
                        connectTimeout = 10000
                        readTimeout = 15000
                    }
                    val payload = JSONObject()
                        .put("text", trimmed)
                        .put("from", fromLang)
                        .put("to", toLang)
                        .toString()
                    conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                    val code = conn.responseCode
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    val txt = stream?.bufferedReader(Charsets.UTF_8)?.readText() ?: ""
                    (code in 200..299) to txt
                }
                val json = JSONObject(bodyText)
                val translated = json.optString("translated", "")
                if (!ok || translated.isEmpty()) {
                    error = json.optString("error", "Không thể dịch lúc này.")
                } else {
                    result = translated
                }
            } catch (_: Exception) {
                error = "Không thể kết nối máy chủ dịch."
            } finally {
                loading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .background(theme.boardBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(theme.toolbarBg)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.fnKeyBg)
                    .clickable { onBack() }
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Quay lại bàn phím",
                    tint = theme.fnKeyText,
                    modifier = Modifier.size(16.dp)
                )
            }

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LangDropdown(fromLang, theme) { fromLang = it }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { swap() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.SwapHoriz, "Đổi chiều dịch", tint = theme.keyText, modifier = Modifier.size(16.dp))
                }
                LangDropdown(toLang, theme) { toLang = it }
            }
        }
        HorizontalDivider(color = theme.divider, thickness = 1.dp)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(theme.keyBg)
                    .border(1.dp, theme.keyBorder, RoundedCornerShape(12.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(42.dp)) {
                    if (source.isEmpty()) {
                        Text(
                            text = "Nhập câu cần dịch...",
                            fontSize = 12.sp,
                            color = theme.keyText.copy(alpha = 0.5f)
                        )
                    }
                    BasicTextField(
                        value = source,
                        onValueChange = { source = it },
                        textStyle = TextStyle(color = theme.keyText, fontSize = 12.sp, lineHeight = 18.sp),
                        cursorBrush = SolidColor(theme.keyText),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    val enabled = !loading && source.isNotBlank()
                    Row(
                        modifier = Modifier
                            .height(28.dp)
                            .alpha(if (enabled) 1f else 0.45f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.accentBg)
                            .clickable(enabled = enabled) { translate() }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = theme.accentText,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = if (loading) "Đang dịch..." else "Dịch ngay",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = theme.accentText
                        )
                    }
                }
            }

            error?.let {
                Text(
                    text = it,
                    fontSize = 12.sp,
                    color = Color(0xFFE11D48),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            if (result.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.suggestionActiveBg)
                        .border(1.dp, theme.keyBorder, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = result,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = theme.keyText,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.accentBg)
                            .clickable { onInsert(result) }
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardReturn, null, tint = theme.accentText, modifier = Modifier.size(14.dp))
                        Text("Chèn", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = theme.accentText)
                    }
                }
            }
        }
    }
}

@Composable
private fun LangDropdown(
    selectedId: String,
    theme: KeyboardThemeTokens,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val currentLabel = LANG_OPTIONS.firstOrNull { it.id == selectedId }?.label ?: selectedId

    Box {
        Box(
            modifier = Modifier
                .height(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(theme.keyBg)
                .border(1.dp, theme.keyBorder, RoundedCornerShape(8.dp))
                .clickable { expanded = true }
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = currentLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = theme.keyText
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            LANG_OPTIONS.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt.label) },
                    onClick = {
                        onSelect(opt.id)
                        expanded = false
                    }
                )
            }
        }
    }
}
