export interface RustFile {
  id: 'lib' | 'cargo' | 'kotlin' | 'build';
  filename: string;
  label: string;
  language: string;
  code: string;
}

export const RUST_FILES: RustFile[] = [
  {
    id: 'lib',
    filename: 'src/lib.rs',
    label: 'Lõi Rust (lib.rs)',
    language: 'rust',
    code: `//! RadeKey Core — Bộ gõ tiếng Êđê & tiếng Việt Telex viết bằng Rust
//! Biên dịch thành thư viện động cho Android NDK (cdylib) hoặc WebAssembly.

use std::ffi::{CStr, CString};
use std::os::raw::c_char;

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum InputMode {
    Ede,
    VietnameseTelex,
    English,
}

/// Kiểm tra chữ cái đầu tiên của cụm ký tự có viết hoa hay không.
fn is_cluster_upper(cluster: &str) -> bool {
    cluster
        .chars()
        .next()
        .map(|c| c.is_uppercase())
        .unwrap_or(false)
}

/// Tách chuỗi Unicode thành danh sách các cụm ký tự cơ sở kèm dấu tổ hợp (combining marks).
/// Đảm bảo "ô̆", "â̆", "ĭ", "ŏ", "ŭ" được xử lý trọn vẹn như 1 ký tự duy nhất.
pub fn split_clusters(input: &str) -> Vec<String> {
    let mut out: Vec<String> = Vec::new();
    for ch in input.chars() {
        let is_mark = matches!(ch as u32, 0x0300..=0x036F);
        if is_mark && !out.is_empty() {
            if let Some(last) = out.last_mut() {
                last.push(ch);
            }
        } else {
            out.push(ch.to_string());
        }
    }
    out
}

/// Xử lý quy tắc gõ tiếng Êđê chuẩn cho RadeKey:
/// - bb -> ƀ / Ƀ, cc -> č / Č, dd -> đ / Đ, nn -> ñ / Ñ
/// - aa -> â / Â, ee -> ê / Ê, oo -> ô / Ô
/// - ii -> ĭ / Ĭ, uu -> ŭ / Ŭ
/// - ox -> ŏ / Ŏ, ôx -> ô̆ / Ô̆, âx -> â̆ / Â̆
/// - ow -> ơ / Ơ
pub fn apply_ede_key(word: &str, key: char) -> String {
    if word.is_empty() {
        return key.to_string();
    }

    let mut clusters = split_clusters(word);
    let last = match clusters.pop() {
        Some(c) => c,
        None => return key.to_string(),
    };

    let upper = is_cluster_upper(&last);
    let last_lower = last.to_lowercase();
    let key_lower = key.to_ascii_lowercase();
    let pick = |lo: &str, hi: &str| if upper { hi } else { lo };

    let replacement: Option<String> = match (last_lower.as_str(), key_lower) {
        // Phụ âm bấm đúp
        ("b", 'b') => Some(pick("ƀ", "Ƀ").into()),
        ("ƀ", 'b') => Some(format!("{}{}", pick("b", "B"), key)),
        ("c", 'c') => Some(pick("č", "Č").into()),
        ("č", 'c') => Some(format!("{}{}", pick("c", "C"), key)),
        ("d", 'd') => Some(pick("đ", "Đ").into()),
        ("đ", 'd') => Some(format!("{}{}", pick("d", "D"), key)),
        ("n", 'n') => Some(pick("ñ", "Ñ").into()),
        ("ñ", 'n') => Some(format!("{}{}", pick("n", "N"), key)),

        // Nguyên âm bấm đúp
        ("a", 'a') => Some(pick("â", "Â").into()),
        ("â", 'a') => Some(format!("{}{}", pick("a", "A"), key)),
        ("e", 'e') => Some(pick("ê", "Ê").into()),
        ("ê", 'e') => Some(format!("{}{}", pick("e", "E"), key)),
        ("o", 'o') => Some(pick("ô", "Ô").into()),
        ("ô", 'o') => Some(format!("{}{}", pick("o", "O"), key)),
        ("i", 'i') => Some(pick("i\u{0306}", "I\u{0306}").into()),
        ("i\u{0306}", 'i') => Some(format!("{}{}", pick("i", "I"), key)),
        ("u", 'u') => Some(pick("u\u{0306}", "U\u{0306}").into()),
        ("u\u{0306}", 'u') => Some(format!("{}{}", pick("u", "U"), key)),

        // o + w -> ơ / Ơ
        ("o", 'w') => Some(pick("ơ", "Ơ").into()),
        ("ơ", 'w') => Some(format!("{}{}", pick("o", "O"), key)),
        ("a", 'w') => Some(pick("ă", "Ă").into()),
        ("u", 'w') => Some(pick("ư", "Ư").into()),

        // Tổ hợp dấu trăng với phím X: ox -> ŏ, ôx -> ô̆, âx -> â̆
        ("o", 'x') => Some(pick("o\u{0306}", "O\u{0306}").into()),
        ("o\u{0306}", 'x') => Some(format!("{}{}", pick("o", "O"), key)),
        ("ô", 'x') => Some(pick("ô\u{0306}", "Ô\u{0306}").into()),
        ("ô\u{0306}", 'x') => Some(format!("{}{}", pick("ô", "Ô"), key)),
        ("â", 'x') => Some(pick("â\u{0306}", "Â\u{0306}").into()),
        ("â\u{0306}", 'x') => Some(format!("{}{}", pick("â", "Â"), key)),
        ("ê", 'x') => Some(pick("ê\u{0306}", "Ê\u{0306}").into()),
        ("ơ", 'x') => Some(pick("ơ\u{0306}", "Ơ\u{0306}").into()),
        ("ư", 'x') => Some(pick("ư\u{0306}", "Ư\u{0306}").into()),
        _ => None,
    };

    let mut result = clusters.join("");
    match replacement {
        Some(rep) => result.push_str(&rep),
        None => {
            result.push_str(&last);
            result.push(key);
        }
    }
    result
}

/// Xóa 1 ký tự trọn vẹn (bao gồm dấu tổ hợp) khi người dùng bấm Backspace.
pub fn backspace_cluster(text: &str) -> String {
    let mut clusters = split_clusters(text);
    clusters.pop();
    clusters.join("")
}

/// Xử lý gõ tiếng Việt Telex cơ bản (dùng chung cho bộ gõ RadeKey).
pub fn apply_telex_key(word: &str, key: char) -> String {
    let lower = key.to_ascii_lowercase();
    if let Some(last) = word.chars().last() {
        let mut prefix = word.to_string();
        prefix.pop();
        let is_up = last.is_uppercase();
        let pick = |lo: char, hi: char| if is_up { hi } else { lo };
        match (last.to_lowercase().next(), lower) {
            (Some('d'), 'd') => {
                prefix.push(pick('đ', 'Đ'));
                return prefix;
            }
            (Some('a'), 'a') => {
                prefix.push(pick('â', 'Â'));
                return prefix;
            }
            (Some('a'), 'w') => {
                prefix.push(pick('ă', 'Ă'));
                return prefix;
            }
            (Some('e'), 'e') => {
                prefix.push(pick('ê', 'Ê'));
                return prefix;
            }
            (Some('o'), 'o') => {
                prefix.push(pick('ô', 'Ô'));
                return prefix;
            }
            (Some('o'), 'w') => {
                prefix.push(pick('ơ', 'Ơ'));
                return prefix;
            }
            (Some('u'), 'w') => {
                prefix.push(pick('ư', 'Ư'));
                return prefix;
            }
            _ => {}
        }
    }
    let mut out = word.to_string();
    out.push(key);
    out
}

/// C-FFI entry point để Android (Kotlin/JNI) gọi trực tiếp lõi Rust.
/// # Safety
/// Con trỏ đầu vào phải là chuỗi C UTF-8 hợp lệ do phía caller quản lý.
#[no_mangle]
pub unsafe extern "C" fn radekey_process_key(
    word_ptr: *const c_char,
    key_char: u32,
    mode: u8,
) -> *mut c_char {
    if word_ptr.is_null() {
        return std::ptr::null_mut();
    }
    let word = match CStr::from_ptr(word_ptr).to_str() {
        Ok(s) => s,
        Err(_) => return std::ptr::null_mut(),
    };
    let key = match char::from_u32(key_char) {
        Some(c) => c,
        None => return std::ptr::null_mut(),
    };

    let output = match mode {
        0 => apply_ede_key(word, key),
        1 => apply_telex_key(word, key),
        _ => format!("{}{}", word, key),
    };

    CString::new(output).unwrap().into_raw()
}

/// Giải phóng bộ nhớ chuỗi do radekey_process_key cấp phát.
/// # Safety
/// Chỉ gọi đúng một lần cho mỗi con trỏ trả về từ radekey_process_key.
#[no_mangle]
pub unsafe extern "C" fn radekey_free_string(ptr: *mut c_char) {
    if !ptr.is_null() {
        drop(CString::from_raw(ptr));
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_ede_rules() {
        assert_eq!(apply_ede_key("b", 'b'), "ƀ");
        assert_eq!(apply_ede_key("B", 'b'), "Ƀ");
        assert_eq!(apply_ede_key("c", 'c'), "č");
        assert_eq!(apply_ede_key("C", 'C'), "Č");
        assert_eq!(apply_ede_key("d", 'd'), "đ");
        assert_eq!(apply_ede_key("D", 'D'), "Đ");
        assert_eq!(apply_ede_key("o", 'o'), "ô");
        assert_eq!(apply_ede_key("O", 'o'), "Ô");
        assert_eq!(apply_ede_key("e", 'e'), "ê");
        assert_eq!(apply_ede_key("E", 'E'), "Ê");
        assert_eq!(apply_ede_key("i", 'i'), "i\u{0306}");
        assert_eq!(apply_ede_key("I", 'i'), "I\u{0306}");
        assert_eq!(apply_ede_key("o", 'x'), "o\u{0306}");
        assert_eq!(apply_ede_key("O", 'x'), "O\u{0306}");
        assert_eq!(apply_ede_key("ô", 'x'), "ô\u{0306}");
        assert_eq!(apply_ede_key("Ô", 'x'), "Ô\u{0306}");
        assert_eq!(apply_ede_key("â", 'x'), "â\u{0306}");
        assert_eq!(apply_ede_key("Â", 'x'), "Â\u{0306}");
        assert_eq!(apply_ede_key("u", 'u'), "u\u{0306}");
        assert_eq!(apply_ede_key("U", 'u'), "U\u{0306}");
        assert_eq!(apply_ede_key("a", 'a'), "â");
        assert_eq!(apply_ede_key("A", 'a'), "Â");
        assert_eq!(apply_ede_key("o", 'w'), "ơ");
        assert_eq!(apply_ede_key("O", 'w'), "Ơ");
    }

    #[test]
    fn test_backspace_cluster() {
        assert_eq!(backspace_cluster("Kô\u{0306}"), "K");
        assert_eq!(backspace_cluster("â\u{0306}"), "");
    }
}
`,
  },
  {
    id: 'cargo',
    filename: 'Cargo.toml',
    label: 'Cargo.toml',
    language: 'toml',
    code: `[package]
name = "radekey_core"
version = "0.1.0"
edition = "2021"
description = "Lõi gõ tiếng Êđê & tiếng Việt Telex cho bàn phím Android RadeKey"

[lib]
name = "radekey_core"
crate-type = ["cdylib", "rlib"]

[profile.release]
opt-level = "z"
lto = true
strip = true

# Lệnh biên dịch cho Android (cài cargo-ndk trước):
# cargo ndk -t arm64-v8a -t armeabi-v7a -o ./app/src/main/jniLibs build --release
#
# Chạy unit test kiểm tra toàn bộ quy tắc tiếng Êđê:
# cargo test
`,
  },
  {
    id: 'kotlin',
    filename: 'RadeKeyIme.kt',
    label: 'Android IME (Kotlin)',
    language: 'kotlin',
    code: `package com.radekey.ime

import android.inputmethodservice.InputMethodService
import android.view.inputmethod.InputConnection

/**
 * Kết nối Android InputMethodService với lõi Rust libradekey_core.so
 */
class RadeKeyImeService : InputMethodService() {

    companion object {
        init {
            System.loadLibrary("radekey_core")
        }
    }

    // Ánh xạ sang hàm radekey_process_key trong src/lib.rs thông qua JNI wrapper
    private external fun nativeProcessKey(word: String, keyCode: Int, mode: Int): String

    private var activeWord = ""
    private var currentMode = 0 // 0: Êđê, 1: Tiếng Việt Telex, 2: English

    fun onKeyPressed(ch: Char) {
        val ic: InputConnection = currentInputConnection ?: return
        if (ch.isLetter()) {
            val nextWord = nativeProcessKey(activeWord, ch.code, currentMode)
            ic.beginBatchEdit()
            if (activeWord.isNotEmpty()) {
                ic.deleteSurroundingText(activeWord.length, 0)
            }
            ic.commitText(nextWord, 1)
            ic.endBatchEdit()
            activeWord = nextWord
        } else {
            ic.commitText(ch.toString(), 1)
            activeWord = ""
        }
    }
}
`,
  },
  {
    id: 'build',
    filename: 'build-android.sh',
    label: 'build-android.sh',
    language: 'bash',
    code: `#!/usr/bin/env bash
set -euo pipefail

# 1. Cài đặt target Rust cho Android
rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android

# 2. Cài công cụ đóng gói NDK (chỉ cần chạy 1 lần)
cargo install cargo-ndk

# 3. Chạy kiểm thử toàn bộ 24 tổ hợp quy tắc tiếng Êđê
cargo test

# 4. Biên dịch libradekey_core.so vào dự án Android Studio
cargo ndk \\
  -t arm64-v8a \\
  -t armeabi-v7a \\
  -t x86_64 \\
  -o ./app/src/main/jniLibs \\
  build --release

echo "Hoàn tất! Tệp thư viện đã nằm trong ./app/src/main/jniLibs"
`,
  },
];

export interface EdeRuleDetail {
  combo: string;
  rawInput: string;
  lower: string;
  upper: string;
  codePoints: string;
  example: string;
}

export const EDE_RULES_LIST: EdeRuleDetail[] = [
  { combo: 'B + B', rawInput: 'bb', lower: 'ƀ', upper: 'Ƀ', codePoints: 'U+0180 / U+0243', example: 'ƀăng · Ƀuôn' },
  { combo: 'C + C', rawInput: 'cc', lower: 'č', upper: 'Č', codePoints: 'U+010D / U+010C', example: 'čơh · Čĭ' },
  { combo: 'D + D', rawInput: 'dd', lower: 'đ', upper: 'Đ', codePoints: 'U+0111 / U+0110', example: 'đưm · Đăm' },
  { combo: 'E + E', rawInput: 'ee', lower: 'ê', upper: 'Ê', codePoints: 'U+00EA / U+00CA', example: 'êđê · Êmă' },
  { combo: 'O + O', rawInput: 'oo', lower: 'ô', upper: 'Ô', codePoints: 'U+00F4 / U+00D4', example: 'pô · Ôn' },
  { combo: 'A + A', rawInput: 'aa', lower: 'â', upper: 'Â', codePoints: 'U+00E2 / U+00C2', example: 'kâo · Âo' },
  { combo: 'I + I', rawInput: 'ii', lower: 'i\u0306', upper: 'I\u0306', codePoints: 'U+0069 + U+0306', example: 'i\u0306 · b\u0069\u0306' },
  { combo: 'U + U', rawInput: 'uu', lower: 'u\u0306', upper: 'U\u0306', codePoints: 'U+0075 + U+0306', example: 'u\u0306 · t\u0075\u0306' },
  { combo: 'O + X', rawInput: 'ox', lower: 'o\u0306', upper: 'O\u0306', codePoints: 'U+006F + U+0306', example: 'o\u0306 · r\u006f\u0306ng' },
  { combo: 'Ô + X', rawInput: 'oox', lower: 'ô\u0306', upper: 'Ô\u0306', codePoints: 'U+00F4 + U+0306', example: 'ô\u0306 · Ô\u0306' },
  { combo: 'Â + X', rawInput: 'aax', lower: 'â\u0306', upper: 'Â\u0306', codePoints: 'U+00E2 + U+0306', example: 'â\u0306 · Â\u0306' },
  { combo: 'O + W', rawInput: 'ow', lower: 'ơ', upper: 'Ơ', codePoints: 'U+01A1 / U+01A0', example: 'mơak · Ơi' },
];
