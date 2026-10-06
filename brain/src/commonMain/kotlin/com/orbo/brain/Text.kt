package com.orbo.brain

// Normalize, tokenize, phrase matching: docs/contracts/brain-algorithm.md §1–3. Pure, deterministic.

internal const val MAX_UNITS = 4000

internal fun normalize(text: String, confusables: Map<Char, String>): String {
    val out = StringBuilder(minOf(text.length, MAX_UNITS + 1))
    var i = 0
    while (i < text.length && out.length < MAX_UNITS) {
        val ch = text[i]
        val code = ch.code
        if (code in 0xD800..0xDBFF && i + 1 < text.length && text[i + 1].code in 0xDC00..0xDFFF) {
            out.append(' ') // astral code point (surrogate pair) -> one space
            i += 2
            continue
        }
        val mapped = confusables[ch]
        when {
            mapped != null -> appendFolded(out, mapped)
            code in 0xD800..0xDFFF -> out.append(' ') // lone surrogate
            else -> appendFolded(out, ch.toString())
        }
        i += 1
    }
    return if (out.length > MAX_UNITS) out.substring(0, MAX_UNITS) else out.toString()
}

private fun appendFolded(out: StringBuilder, s: String) {
    for (c in s) out.append(if (c in 'A'..'Z') (c.code + 32).toChar() else c)
}

internal fun tokenize(normalized: String): List<String> {
    val tokens = ArrayList<String>()
    val run = StringBuilder()
    for (ch in normalized) {
        if (ch in 'a'..'z' || ch in '0'..'9') {
            run.append(ch)
            continue
        }
        if (run.isNotEmpty()) {
            tokens.add(run.toString())
            run.clear()
        }
        if (ch == '$' || ch == '+') tokens.add(ch.toString())
    }
    if (run.isNotEmpty()) tokens.add(run.toString())
    return tokens
}

internal sealed interface Atom {
    fun matches(token: String): Boolean
    data class Word(val value: String) : Atom { override fun matches(token: String) = token == value }
    data class Prefix(val value: String) : Atom { override fun matches(token: String) = token.startsWith(value) }
    data object Num : Atom {
        override fun matches(token: String) = token.isNotEmpty() && token.all { it in '0'..'9' }
    }
}

internal data class Slot(val alternatives: List<List<Atom>>, val optional: Boolean)

internal fun compilePhrase(phrase: String, confusables: Map<Char, String>): List<Slot> {
    val slots = phrase.split(" ").filter { it.isNotEmpty() }.map { raw ->
        val optional = raw.startsWith("[") && raw.endsWith("]")
        val body = if (optional) raw.substring(1, raw.length - 1) else raw
        val alternatives = body.split("|").map { alt ->
            if (alt == "<num>") return@map listOf<Atom>(Atom.Num)
            val star = alt.endsWith("*")
            val toks = tokenize(normalize(if (star) alt.dropLast(1) else alt, confusables))
            require(toks.isNotEmpty()) { "empty alternative in phrase '$phrase'" }
            toks.mapIndexed { idx, t -> if (star && idx == toks.lastIndex) Atom.Prefix(t) else Atom.Word(t) }
        }
        Slot(alternatives, optional)
    }
    require(slots.isNotEmpty() && slots.any { !it.optional }) { "phrase '$phrase' must have a required slot" }
    return slots
}

private fun matchFrom(tokens: List<String>, i: Int, slots: List<Slot>, k: Int): Boolean {
    if (k == slots.size) return true
    val slot = slots[k]
    for (alt in slot.alternatives) {
        val end = i + alt.size
        if (end <= tokens.size && alt.indices.all { j -> alt[j].matches(tokens[i + j]) }) {
            if (matchFrom(tokens, end, slots, k + 1)) return true
        }
    }
    return slot.optional && matchFrom(tokens, i, slots, k + 1)
}

internal fun phraseFires(tokens: List<String>, slots: List<Slot>): Boolean =
    tokens.indices.any { matchFrom(tokens, it, slots, 0) }

internal fun hostOf(url: String?, confusables: Map<Char, String>): String? {
    if (url == null || url.isEmpty()) return null
    val u = normalize(url.trim(), confusables)
    val sep = u.indexOf("://")
    if (sep <= 0) return null
    var rest = u.substring(sep + 3)
    for (stop in charArrayOf('/', '?', '#', ':')) {
        val cut = rest.indexOf(stop)
        if (cut >= 0) rest = rest.substring(0, cut)
    }
    return rest.ifEmpty { null }
}

internal fun hostMatches(host: String?, suffix: String): Boolean {
    if (host == null) return false
    val bare = suffix.removePrefix(".")
    return host == bare || host.endsWith(".$bare")
}
