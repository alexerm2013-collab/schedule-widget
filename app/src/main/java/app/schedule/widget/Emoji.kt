package app.schedule.widget

object Emoji {
    val all = listOf(
        "➗", "📐", "🧮", "🔢", "🧪", "🔬",
        "🧬", "🌍", "🗺️", "📜", "🏛️", "📖",
        "📚", "✍️", "📝", "🗣️", "💬", "🇬🇧",
        "🇪🇸", "🇫🇷", "🇩🇪", "🇷🇺", "🎵", "🎨",
        "🎭", "⚽", "🏀", "🏃", "🤸", "💻",
        "🔧", "⚙️", "💡", "🙏", "🤝", "❤️",
        "🧠", "💰", "🍎", "🎬", "🏆", "⭐",
        "📊", "🧩"
    )

    private const val W0 = "(^|[^\\p{L}])"
    private const val W1 = "([^\\p{L}]|$)"

    // Автоподбор смайлика по названию предмета (если ты не выбрал свой)
    private val rules = listOf(
        Pair(Regex("(?iu)geometr|геометр"), "📐"),
        Pair(Regex("(?iu)matem|math|матем|алгебр"), "➗"),
        Pair(Regex("(?iu)educaci[oó]n f[ií]sica|physical|deport|физкульт|физическая культура|" + W0 + "(ef|pe)" + W1), "⚽"),
        Pair(Regex("(?iu)f[ií]sic|qu[ií]mic|chem|physic|физик|хим|" + W0 + "fq" + W1), "🧪"),
        Pair(Regex("(?iu)biolog|natural|био"), "🧬"),
        Pair(Regex("(?iu)ingl|engl|англ"), "🇬🇧"),
        Pair(Regex("(?iu)franc|french|франц"), "🇫🇷"),
        Pair(Regex("(?iu)alem[aá]n|german|немец"), "🇩🇪"),
        Pair(Regex("(?iu)русск|russian"), "✍️"),
        Pair(Regex("(?iu)lengua|literat|литератур|spanish|español|испан"), "📖"),
        Pair(Regex("(?iu)geograf|geogr|histor|истор|геогр|" + W0 + "geh" + W1), "🌍"),
        Pair(Regex("(?iu)pl[aá]stic|dibujo|рисов|искусств|" + W0 + "(art|arte|изо)" + W1), "🎨"),
        Pair(Regex("(?iu)m[uú]sic|муз"), "🎵"),
        Pair(Regex("(?iu)tecnolog|inform|comput|програм|технолог|" + W0 + "tic" + W1), "💻"),
        Pair(Regex("(?iu)relig|религ"), "🙏"),
        Pair(Regex("(?iu)valores|[eé]tica|этик"), "🤝"),
        Pair(Regex("(?iu)tutor|разговор о важном|классный час"), "💬"),
        Pair(Regex("(?iu)econom|экономик"), "💰"),
        Pair(Regex("(?iu)filosof|философ|psicolog"), "🧠")
    )

    fun guess(n: String): String {
        for ((r, e) in rules) if (r.containsMatchIn(n)) return e
        return ""
    }
}

// "-" = смайлик отключён вручную; пусто = подбирать автоматически
fun Item.emoji(): String = when {
    t != "l" -> ""
    em == "-" -> ""
    em.isNotBlank() -> em
    else -> Emoji.guess(n)
}
