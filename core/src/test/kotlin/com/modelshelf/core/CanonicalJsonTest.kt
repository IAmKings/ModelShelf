package com.modelshelf.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CanonicalJsonTest {

    @Test
    fun `对象键按 UTF-16 码元升序排列`() {
        val value = JsonValue.Obj(
            linkedMapOf(
                "b" to JsonValue.Num(1),
                "a" to JsonValue.Num(2),
                "C" to JsonValue.Num(3),
            ),
        )
        // 'C'(67) < 'a'(97) < 'b'(98)：注意不是字母序而是码元序
        assertEquals("""{"C":3,"a":2,"b":1}""", CanonicalJson.encode(value))
    }

    @Test
    fun `非 ASCII 键按码元序排在 ASCII 之后`() {
        val value = JsonValue.Obj(
            linkedMapOf(
                "é" to JsonValue.Str("x"),
                "z" to JsonValue.Str("y"),
                "中文" to JsonValue.Str("z"),
            ),
        )
        assertEquals("""{"z":"y","é":"x","中文":"z"}""", CanonicalJson.encode(value))
    }

    @Test
    fun `插入顺序不影响输出`() {
        val first = JsonValue.Obj(linkedMapOf("x" to JsonValue.Num(1), "y" to JsonValue.Num(2)))
        val second = JsonValue.Obj(linkedMapOf("y" to JsonValue.Num(2), "x" to JsonValue.Num(1)))
        assertEquals(CanonicalJson.encode(first), CanonicalJson.encode(second))
    }

    @Test
    fun `字符串转义只覆盖引号反斜杠与控制字符`() {
        val raw = "a\"b\\c\nd\te\u0001f"
        assertEquals("\"a\\\"b\\\\c\\nd\\te\\u0001f\"", CanonicalJson.encode(JsonValue.Str(raw)))
    }

    @Test
    fun `中文与 emoji 原样输出不转义`() {
        val raw = "模型库🚀"
        assertEquals("\"模型库🚀\"", CanonicalJson.encode(JsonValue.Str(raw)))
    }

    @Test
    fun `空对象与空数组`() {
        assertEquals("{}", CanonicalJson.encode(JsonValue.Obj(emptyMap())))
        assertEquals("[]", CanonicalJson.encode(JsonValue.Arr(emptyList())))
    }

    @Test
    fun `嵌套结构的输出顺序稳定`() {
        val value = JsonValue.Obj(
            linkedMapOf(
                "files" to JsonValue.Arr(
                    listOf(
                        JsonValue.Obj(linkedMapOf("size" to JsonValue.Num(3), "path" to JsonValue.Str("a"))),
                        JsonValue.Obj(linkedMapOf("path" to JsonValue.Str("b"), "size" to JsonValue.Num(5))),
                    ),
                ),
                "entry" to JsonValue.Str("a"),
                "nested" to JsonValue.Obj(linkedMapOf("flag" to JsonValue.Bool(true), "none" to JsonValue.Null)),
            ),
        )
        assertEquals(
            """{"entry":"a","files":[{"path":"a","size":3},{"path":"b","size":5}],"nested":{"flag":true,"none":null}}""",
            CanonicalJson.encode(value),
        )
    }

    @Test
    fun `孤立代理项被拒绝而不是写出非法 UTF-8`() {
        val lone = "\uD83D"
        assertThrows(IllegalArgumentException::class.java) {
            CanonicalJson.encode(JsonValue.Str(lone))
        }
    }

    @Test
    fun `超出安全整数范围的数字被拒绝`() {
        assertThrows(IllegalArgumentException::class.java) {
            JsonValue.Num(JsonValue.Num.MAX_SAFE_INTEGER + 1)
        }
    }

    @Test
    fun `安全整数边界可表示`() {
        val max = JsonValue.Num(JsonValue.Num.MAX_SAFE_INTEGER)
        assertEquals("${JsonValue.Num.MAX_SAFE_INTEGER}", CanonicalJson.encode(max))
        assertEquals("-1", CanonicalJson.encode(JsonValue.Num(-1)))
        assertEquals("0", CanonicalJson.encode(JsonValue.Num(0)))
    }
}
