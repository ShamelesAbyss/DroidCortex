package com.nyx.ai.nativeinference

/** Strict bounded JSON syntax validation, independent of permissive org.json parsing. */
object CortexJson {
    fun requireObject(text: String) {
        require(text.length <= 1024 * 1024) { "Structured output exceeds safe size" }
        Parser(text).validate()
    }
    private class Parser(val text: String) {
        var pos = 0
        fun invalid(): Nothing = throw IllegalArgumentException("Cortex output is not a complete strict JSON object")
        fun peek(): Char = text.getOrNull(pos) ?: '\u0000'
        fun ws() { while (peek() in " \t\r\n") pos++ }
        fun expect(c: Char) { if (peek() != c) invalid(); pos++ }
        fun validate() { ws(); if (peek() != '{') invalid(); value(0); ws(); if (pos != text.length) invalid() }
        fun value(depth: Int) {
            if (depth > 32) invalid()
            ws()
            when (peek()) {
                '{' -> {
                    pos++; ws()
                    val keys = HashSet<String>()
                    if (peek() != '}') while (true) {
                        if (peek() != '"' || !keys.add(string())) invalid()
                        ws(); expect(':'); value(depth + 1); ws()
                        if (peek() != ',') break
                        pos++; ws()
                    }
                    expect('}')
                }
                '[' -> {
                    pos++; ws()
                    if (peek() != ']') while (true) {
                        value(depth + 1); ws()
                        if (peek() != ',') break
                        pos++; ws()
                    }
                    expect(']')
                }
                '"' -> string()
                't' -> literal("true")
                'f' -> literal("false")
                'n' -> literal("null")
                '-', in '0'..'9' -> number()
                else -> invalid()
            }
        }
        fun literal(value: String) { if (!text.startsWith(value, pos)) invalid(); pos += value.length }
        fun number() {
            if (peek() == '-') pos++
            if (peek() == '0') pos++ else {
                if (peek() !in '1'..'9') invalid()
                while (peek() in '0'..'9') pos++
            }
            if (peek() == '.') { pos++; digits() }
            if (peek() == 'e' || peek() == 'E') {
                pos++; if (peek() == '+' || peek() == '-') pos++; digits()
            }
        }
        fun digits() { if (peek() !in '0'..'9') invalid(); while (peek() in '0'..'9') pos++ }
        fun string(): String {
            expect('"'); val value = StringBuilder()
            while (true) {
                val c = peek(); pos++
                when {
                    c == '"' -> return value.toString()
                    c == '\\' -> {
                        val escape = peek(); pos++
                        value.append(when (escape) {
                            '"', '\\', '/' -> escape
                            'b' -> '\b'; 'f' -> '\u000c'; 'n' -> '\n'; 'r' -> '\r'; 't' -> '\t'
                            'u' -> {
                                if (pos + 4 > text.length) invalid()
                                var code = 0
                                repeat(4) { code = code * 16 + (text[pos++].digitToIntOrNull(16) ?: invalid()) }
                                code.toChar()
                            }
                            else -> invalid()
                        })
                    }
                    c < ' ' -> invalid()
                    else -> value.append(c)
                }
            }
        }
    }
}
