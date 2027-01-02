package com.shelf.launcher.data

/**
 * 954: names the way a person looks for them - one rule for sorting, for the letter jumps and for every search. "Pokémon" was not found with
 * "pokemon", "Ōkami" and "Čudo" stood behind Z under "#".
 */
internal object NameText {
    private val MARKS = Regex("\\p{Mn}+")

    /** Lower case, accents off ("Pokémon" -> "pokemon", "Đoković" -> "dokovic"); other scripts stay as they are. */
    fun fold(s: String): String {
        if (s.all { it.code < 128 }) return s.lowercase().trim()
        val flat = MARKS.replace(java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD), "").lowercase().trim()
        return buildString(flat.length) {
            for (c in flat) when (c) {
                'đ', 'ð' -> append('d'); 'ø' -> append('o'); 'ł' -> append('l'); 'ı' -> append('i')
                'ß' -> append("ss"); 'æ' -> append("ae"); 'œ' -> append("oe"); 'þ' -> append("th")
                '’', '‘' -> append('\''); '–', '—' -> append('-')
                else -> append(c)
            }
        }
    }

    /** The letter a name is under in a list sorted by it: A-Z, '#' for the rest. */
    fun letter(s: String): Char = fold(s).firstOrNull()?.uppercaseChar()?.takeIf { it in 'A'..'Z' } ?: '#'

    /** Does [name] answer [query]? Accents never matter; from four letters on neither do spaces and signs ("spiderman" finds "Spider-Man"). */
    fun has(name: String, query: String): Boolean {
        val q = fold(query); if (q.isEmpty()) return true
        val n = fold(name); if (q in n) return true
        val bare = q.filter { it.isLetterOrDigit() }
        return bare.length >= 4 && bare in n.filter { it.isLetterOrDigit() }
    }
}
