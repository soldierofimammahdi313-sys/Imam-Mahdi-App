package com.example.ai

import android.content.Context
import java.text.Normalizer

/**
 * Pure-Kotlin BERT WordPiece tokenizer reading standard Hugging Face vocab.txt.
 * Avoids fragile JNI tokenizer dependencies while matching bge-micro-v2 / MiniLM token IDs identically.
 */
class WordPieceTokenizer(
    private val vocab: Map<String, Int>,
    private val maxLength: Int = 128
) {
    private val clsId: Int = vocab["[CLS]"] ?: 101
    private val sepId: Int = vocab["[SEP]"] ?: 102
    private val unkId: Int = vocab["[UNK]"] ?: 100

    data class TokenizedInput(
        val inputIds: LongArray,
        val attentionMask: LongArray,
        val tokenTypeIds: LongArray
    )

    fun tokenize(text: String): TokenizedInput {
        val cleanTokens = basicTokenize(text)
        val wpIds = ArrayList<Int>(maxLength)
        wpIds.add(clsId)

        for (token in cleanTokens) {
            if (wpIds.size >= maxLength - 1) break
            wordPieceSplit(token, wpIds)
        }
        wpIds.add(sepId)

        val seqLen = wpIds.size
        val inputIds = LongArray(seqLen) { idx -> wpIds[idx].toLong() }
        val attentionMask = LongArray(seqLen) { 1L }
        val tokenTypeIds = LongArray(seqLen) { 0L }
        return TokenizedInput(inputIds, attentionMask, tokenTypeIds)
    }

    private fun basicTokenize(raw: String): List<String> {
        val stripped = stripAccents(raw.lowercase())
        val out = ArrayList<String>()
        val cur = StringBuilder()

        for (ch in stripped) {
            when {
                ch.isWhitespace() || isControl(ch) -> {
                    if (cur.isNotEmpty()) {
                        out.add(cur.toString())
                        cur.setLength(0)
                    }
                }
                isPunctuation(ch) -> {
                    if (cur.isNotEmpty()) {
                        out.add(cur.toString())
                        cur.setLength(0)
                    }
                    out.add(ch.toString())
                }
                else -> cur.append(ch)
            }
        }
        if (cur.isNotEmpty()) out.add(cur.toString())
        return out
    }

    private fun wordPieceSplit(token: String, outIds: MutableList<Int>) {
        if (token.length > 100) {
            outIds.add(unkId)
            return
        }
        var start = 0
        val subIds = ArrayList<Int>(4)
        var isBad = false
        while (start < token.length) {
            var end = token.length
            var curSubId = -1
            while (start < end) {
                val substr = if (start > 0) "##${token.substring(start, end)}" else token.substring(start, end)
                val found = vocab[substr]
                if (found != null) {
                    curSubId = found
                    break
                }
                end--
            }
            if (curSubId == -1) {
                isBad = true
                break
            }
            subIds.add(curSubId)
            start = end
        }
        if (isBad) {
            if (outIds.size < maxLength - 1) outIds.add(unkId)
        } else {
            for (id in subIds) {
                if (outIds.size >= maxLength - 1) break
                outIds.add(id)
            }
        }
    }

    private fun stripAccents(s: String): String {
        val decomposed = Normalizer.normalize(s, Normalizer.Form.NFD)
        val sb = StringBuilder(decomposed.length)
        for (ch in decomposed) {
            if (Character.getType(ch) != Character.NON_SPACING_MARK.toInt()) {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun isControl(ch: Char): Boolean {
        if (ch == '\t' || ch == '\n' || ch == '\r') return false
        val type = Character.getType(ch)
        return type == Character.CONTROL.toInt() || type == Character.FORMAT.toInt()
    }

    private fun isPunctuation(ch: Char): Boolean {
        val code = ch.code
        if ((code in 33..47) || (code in 58..64) || (code in 91..96) || (code in 123..126)) return true
        val type = Character.getType(ch)
        return type == Character.CONNECTOR_PUNCTUATION.toInt() ||
            type == Character.DASH_PUNCTUATION.toInt() ||
            type == Character.START_PUNCTUATION.toInt() ||
            type == Character.END_PUNCTUATION.toInt() ||
            type == Character.INITIAL_QUOTE_PUNCTUATION.toInt() ||
            type == Character.FINAL_QUOTE_PUNCTUATION.toInt() ||
            type == Character.OTHER_PUNCTUATION.toInt()
    }

    companion object {
        fun fromAsset(context: Context, assetPath: String = "ai/vocab.txt"): WordPieceTokenizer {
            val map = HashMap<String, Int>(32768)
            context.assets.open(assetPath).bufferedReader().useLines { lines ->
                lines.forEachIndexed { index, token ->
                    if (token.isNotEmpty()) map[token] = index
                }
            }
            return WordPieceTokenizer(map)
        }
    }
}
