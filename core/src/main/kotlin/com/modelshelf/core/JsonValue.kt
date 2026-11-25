package com.modelshelf.core

/**
 * 受控 JSON 值模型：只覆盖共享库协议用得到的数据形态。
 *
 * 刻意不引入通用 JSON 库：协议只需要「按 RFC 8785 规范化输出」，而规范化最容易出错的地方
 * （键排序、字符串转义、数字表示）恰恰需要被单测逐条钉住，用库反而看不清边界。
 *
 * 数字只接受整数（Long）。RFC 8785 对小数要求 ECMAScript 的最短往返表示，
 * 而共享库协议里出现的数字只有文件字节数、版本号、时间戳，全部是整数；
 * 因此拒绝非整数是**收紧**而不是缺失——比偷偷用 `Double.toString()` 更安全。
 */
sealed interface JsonValue {

    data class Obj(val entries: Map<String, JsonValue>) : JsonValue {
        companion object {
            fun of(vararg pairs: Pair<String, JsonValue>): Obj = Obj(linkedMapOf(*pairs))
        }
    }

    data class Arr(val items: List<JsonValue>) : JsonValue

    data class Str(val value: String) : JsonValue

    /** 整数值。取值范围受 JSON 安全整数约束（|value| <= 2^53-1）。 */
    data class Num(val value: Long) : JsonValue {
        init {
            require(value <= MAX_SAFE_INTEGER && value >= -MAX_SAFE_INTEGER) {
                "JSON 安全整数范围外：$value"
            }
        }

        companion object {
            const val MAX_SAFE_INTEGER: Long = 9_007_199_254_740_991L
        }
    }

    data class Bool(val value: Boolean) : JsonValue

    data object Null : JsonValue
}

/**
 * RFC 8785（JSON Canonicalization Scheme）子集实现。
 *
 * 规则：
 * - 对象键按 UTF-16 code unit 升序排列（Kotlin 的 `String.compareTo` 即此语义）；
 * - 字符串只转义 `"`、`\` 与 U+0000–U+001F，其余字符（含中文、emoji）原样输出；
 * - 控制字符优先用短转义（`\b \f \n \r \t`），否则用 `\u00xx` 小写十六进制；
 * - 不接受孤立代理项（RFC 8785 要求按 UTF-8 编码，孤立代理无法编码）。
 */
object CanonicalJson {

    fun encode(value: JsonValue): String = buildString(64) { write(value) }

    private fun StringBuilder.write(value: JsonValue) {
        when (value) {
            is JsonValue.Obj -> {
                append('{')
                var first = true
                for (key in value.entries.keys.sorted()) {
                    if (!first) append(',')
                    first = false
                    writeString(key)
                    append(':')
                    write(value.entries.getValue(key))
                }
                append('}')
            }

            is JsonValue.Arr -> {
                append('[')
                value.items.forEachIndexed { index, item ->
                    if (index > 0) append(',')
                    write(item)
                }
                append(']')
            }

            is JsonValue.Str -> writeString(value.value)
            is JsonValue.Num -> append(value.value.toString())
            is JsonValue.Bool -> append(if (value.value) "true" else "false")
            JsonValue.Null -> append("null")
        }
    }

    private fun StringBuilder.writeString(raw: String) {
        append('"')
        var index = 0
        while (index < raw.length) {
            val char = raw[index]
            when {
                char == '"' -> append("\\\"")
                char == '\\' -> append("\\\\")
                char == '\b' -> append("\\b")
                char == '\u000C' -> append("\\f")
                char == '\n' -> append("\\n")
                char == '\r' -> append("\\r")
                char == '\t' -> append("\\t")
                char < ' ' -> append("\\u00").append(HEX[(char.code shr 4) and 0xF]).append(HEX[char.code and 0xF])
                char.isHighSurrogate() -> {
                    // 合法代理对必须成对出现；孤立高代理无法按 UTF-8 编码。
                    require(index + 1 < raw.length && raw[index + 1].isLowSurrogate()) {
                        "字符串含孤立高代理，位置 $index"
                    }
                    append(char)
                    append(raw[index + 1])
                    index += 2
                    continue
                }

                char.isLowSurrogate() -> error("字符串含孤立低代理，位置 $index")
                else -> append(char)
            }
            index++
        }
        append('"')
    }

    private const val HEX = "0123456789abcdef"

    /** 校验字符串里没有孤立代理（调用方在写入前使用）。 */
    fun requireNoLoneSurrogate(value: String, where: String) {
        var index = 0
        while (index < value.length) {
            val char = value[index]
            if (char.isHighSurrogate()) {
                require(index + 1 < value.length && value[index + 1].isLowSurrogate()) {
                    "$where 含孤立高代理，位置 $index"
                }
                index += 2
                continue
            }
            require(!char.isLowSurrogate()) { "$where 含孤立低代理，位置 $index" }
            index++
        }
    }
}
