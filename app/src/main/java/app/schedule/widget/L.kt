package app.schedule.widget

import android.content.Context

object L {
    private val m: Map<String, Array<String>> = mapOf(
        "title" to arrayOf("Расписание", "Schedule", "Horario"),
        "hint" to arrayOf(
            "Заполни 1-й урок: время и предмет. Затем жми «+ урок» и «+ перемена» — время подставится само.",
            "Fill in lesson 1: time and subject. Then tap “+ lesson” and “+ break”: the time is filled in automatically.",
            "Rellena la 1.ª clase: hora y asignatura. Luego pulsa «+ clase» y «+ recreo»: la hora se completa sola."
        ),
        "lesson" to arrayOf("Урок", "Lesson", "Clase"),
        "break" to arrayOf("Перемена", "Break", "Recreo"),
        "subject" to arrayOf("Предмет", "Subject", "Asignatura"),
        "hw_opt" to arrayOf("ДЗ (необязательно)", "Homework (optional)", "Deberes (opcional)"),
        "add_l" to arrayOf("+ урок", "+ lesson", "+ clase"),
        "add_b" to arrayOf("+ перемена", "+ break", "+ recreo"),
        "copy" to arrayOf("Копировать на Пн–Пт", "Copy to Mon–Fri", "Copiar a lun–vie"),
        "copied" to arrayOf("Скопировано на Пн–Пт", "Copied to Mon–Fri", "Copiado a lun–vie"),
        "accent" to arrayOf("Цвет акцента", "Accent color", "Color de acento"),
        "bgc" to arrayOf("Цвет фона", "Background color", "Color de fondo"),
        "glass" to arrayOf("Liquid glass", "Liquid glass", "Liquid glass"),
        "lang" to arrayOf("Язык", "Language", "Idioma"),
        "foot" to arrayOf(
            "Виджет: долгое нажатие на рабочий стол → Виджеты → Расписание. Нажатие на виджет открывает это окно.",
            "Widget: long-press the home screen → Widgets → Schedule. Tapping the widget opens this screen.",
            "Widget: mantén pulsado el escritorio → Widgets → Horario. Al tocar el widget se abre esta pantalla."
        ),
        "cls_title" to arrayOf("Задания из Google Classroom", "Google Classroom tasks", "Tareas de Google Classroom"),
        "cls_perm" to arrayOf("Разрешить доступ к календарю", "Allow calendar access", "Permitir acceso al calendario"),
        "cls_none" to arrayOf(
            "Заданий не найдено. Открой Google Календарь и нажми «Обновить».",
            "No tasks found. Open Google Calendar and tap “Refresh”.",
            "No hay tareas. Abre Google Calendar y pulsa «Actualizar»."
        ),
        "cls_info" to arrayOf(
            "Задание появится под уроком, если название урока входит в название класса или задания. ДЗ, вписанное вручную, важнее.",
            "A task appears under a lesson if the lesson name is part of the class or task name. Manually typed homework takes priority.",
            "La tarea aparece bajo la clase si el nombre de la clase está en el nombre del curso o la tarea. Los deberes escritos a mano tienen prioridad."
        ),
        "none_today" to arrayOf("Сегодня уроков нет", "No lessons today", "Hoy no hay clases"),
        "next" to arrayOf("Следующий урок:", "Next lesson:", "Próxima clase:"),
        "now" to arrayOf("Идёт урок %d", "Lesson %d in progress", "Clase %d en curso"),
        "till_end" to arrayOf("До конца:", "Until end:", "Hasta el final:"),
        "before" to arrayOf("До начала уроков", "Before lessons", "Antes de las clases"),
        "recess" to arrayOf("Перемена", "Break", "Recreo"),
        "first" to arrayOf("Первый урок:", "First lesson:", "Primera clase:"),
        "in" to arrayOf("через ", "in ", "en "),
        "over" to arrayOf("Уроки закончились", "Lessons are over", "Clases terminadas"),
        "g_night" to arrayOf("Доброй ночи", "Good night", "Buenas noches"),
        "g_morning" to arrayOf("Доброе утро", "Good morning", "Buenos días"),
        "g_day" to arrayOf("Добрый день", "Good afternoon", "Buenas tardes"),
        "g_eve" to arrayOf("Добрый вечер", "Good evening", "Buenas noches"),
        "add_in_app" to arrayOf("Добавь уроки в приложении", "Add lessons in the app", "Añade clases en la app"),
        "hw" to arrayOf("ДЗ: ", "HW: ", "Deberes: "),
        "tomorrow" to arrayOf("завтра", "tomorrow", "mañana"),
        "week" to arrayOf("через неделю", "in a week", "en una semana"),
        "at" to arrayOf(" в ", " at ", " a las "),
        "hr" to arrayOf("ч.", "h", "h"),
        "min" to arrayOf("мин", "min", "min"),
        "days" to arrayOf(
            "Вс,Пн,Вт,Ср,Чт,Пт,Сб",
            "Sun,Mon,Tue,Wed,Thu,Fri,Sat",
            "Dom,Lun,Mar,Mié,Jue,Vie,Sáb"
        )
    )

    fun t(c: Context, k: String): String {
        val a = m[k] ?: return k
        return a[Store.lang(c)]
    }
}
