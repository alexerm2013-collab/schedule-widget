package app.schedule.widget

import android.content.Context

// Порядок языков: ru, en, es, fr, de, pt, it, zh, ar, hi
object L {
    private val m: Map<String, Array<String>> = mapOf(
        "title" to arrayOf("Расписание", "Schedule", "Horario", "Emploi du temps", "Stundenplan", "Horário", "Orario", "课程表", "الجدول الدراسي", "समय सारणी"),
        "save" to arrayOf("Сохранить", "Save", "Guardar", "Enregistrer", "Speichern", "Salvar", "Salva", "保存", "حفظ", "सहेजें"),
        "saved" to arrayOf("Сохранено", "Saved", "Guardado", "Enregistré", "Gespeichert", "Salvo", "Salvato", "已保存", "تم الحفظ", "सहेजा गया"),
        "save_new" to arrayOf("Сохранить как новое", "Save as new", "Guardar como nuevo", "Enregistrer comme nouveau", "Als neu speichern", "Salvar como novo", "Salva come nuovo", "另存为新的", "حفظ كجديد", "नए के रूप में सहेजें"),
        "delete" to arrayOf("Удалить", "Delete", "Eliminar", "Supprimer", "Löschen", "Excluir", "Elimina", "删除", "حذف", "हटाएँ"),
        "delete_q" to arrayOf("Удалить расписание «%s»?", "Delete schedule “%s”?", "¿Eliminar el horario «%s»?", "Supprimer l'emploi du temps « %s » ?", "Stundenplan „%s“ löschen?", "Excluir o horário «%s»?", "Eliminare l'orario «%s»?", "删除课程表“%s”？", "حذف الجدول «%s»؟", "क्या समय सारणी «%s» हटानी है?"),
        "cancel" to arrayOf("Отмена", "Cancel", "Cancelar", "Annuler", "Abbrechen", "Cancelar", "Annulla", "取消", "إلغاء", "रद्द करें"),
        "sched_name" to arrayOf("Название расписания", "Schedule name", "Nombre del horario", "Nom de l'emploi du temps", "Name des Stundenplans", "Nome do horário", "Nome dell'orario", "课程表名称", "اسم الجدول", "समय सारणी का नाम"),
        "foot2" to arrayOf("В виджете нажми на название расписания слева вверху, чтобы переключить расписание.", "In the widget, tap the schedule name at the top left to switch schedules.", "En el widget, toca el nombre del horario (arriba a la izquierda) para cambiar de horario.", "Dans le widget, touche le nom de l'emploi du temps (en haut à gauche) pour changer.", "Tippe im Widget oben links auf den Namen des Stundenplans, um zu wechseln.", "No widget, toque no nome do horário (canto superior esquerdo) para alternar.", "Nel widget, tocca il nome dell'orario in alto a sinistra per cambiarlo.", "在小组件中点击左上角的课程表名称即可切换。", "في الأداة، اضغط على اسم الجدول في أعلى اليسار للتبديل.", "विजेट में ऊपर बाईं ओर समय सारणी के नाम पर टैप करके बदलें।"),
        "cal_title" to arrayOf("Календари классов", "Class calendars", "Calendarios de clases", "Calendriers des classes", "Klassenkalender", "Calendários das turmas", "Calendari delle classi", "班级日历", "تقويمات الصفوف", "क्लास कैलेंडर"),
        "cal_hint" to arrayOf("Включи календари своих классов (например, 26-27), чтобы задания появились в списке и в виджете. Синхронизация занимает минуту.", "Turn on your class calendars (for example 26-27) so tasks show up in the list and in the widget. Syncing takes a minute.", "Activa los calendarios de tus clases (por ejemplo 26-27) para que las tareas aparezcan en la lista y en el widget. La sincronización tarda un minuto.", "Active les calendriers de tes classes (par ex. 26-27) pour que les devoirs apparaissent dans la liste et le widget. La synchronisation prend une minute.", "Schalte die Kalender deiner Klassen ein (z. B. 26-27), damit Aufgaben in der Liste und im Widget erscheinen. Die Synchronisierung dauert eine Minute.", "Ative os calendários das suas turmas (por exemplo 26-27) para que as tarefas apareçam na lista e no widget. A sincronização leva um minuto.", "Attiva i calendari delle tue classi (ad es. 26-27) per vedere i compiti nell'elenco e nel widget. La sincronizzazione richiede un minuto.", "开启你所在班级的日历（例如 26-27），作业才会显示在列表和小组件中。同步需要大约一分钟。", "فعّل تقويمات صفوفك (مثل 26-27) لتظهر المهام في القائمة وفي الأداة. تستغرق المزامنة دقيقة.", "अपनी क्लास के कैलेंडर चालू करें (जैसे 26-27) ताकि कार्य सूची और विजेट में दिखें। सिंक होने में एक मिनट लगता है।"),
        "cal_perm" to arrayOf("Разрешить изменение календарей", "Allow calendar changes", "Permitir cambios en el calendario", "Autoriser la modification des calendriers", "Kalenderänderungen erlauben", "Permitir alterações na agenda", "Consenti modifiche al calendario", "允许修改日历", "السماح بتعديل التقويم", "कैलेंडर बदलने की अनुमति दें"),
        "settings" to arrayOf("Настройки", "Settings", "Ajustes", "Paramètres", "Einstellungen", "Configurações", "Impostazioni", "设置", "الإعدادات", "सेटिंग्स"),
        "hint" to arrayOf(
            "Заполни 1-й урок: время и предмет. Затем жми «+ урок» и «+ перемена» — время подставится само.",
            "Fill in lesson 1: time and subject. Then tap “+ lesson” and “+ break”: the time is filled in automatically.",
            "Rellena la 1.ª clase: hora y asignatura. Luego pulsa «+ clase» y «+ recreo»: la hora se completa sola.",
            "Remplis le 1er cours : heure et matière. Puis appuie sur « + cours » et « + pause » : l'heure se remplit automatiquement.",
            "Trage die 1. Stunde ein: Zeit und Fach. Tippe dann auf „+ Stunde“ und „+ Pause“ – die Zeit wird automatisch ergänzt.",
            "Preencha a 1.ª aula: horário e disciplina. Depois toque em «+ aula» e «+ intervalo»: o horário é preenchido automaticamente.",
            "Compila la 1ª lezione: orario e materia. Poi tocca «+ lezione» e «+ pausa»: l'orario si compila da solo.",
            "先填写第1节课的时间和科目，然后点“+ 课程”和“+ 课间”，时间会自动填好。",
            "املأ الحصة الأولى: الوقت والمادة. ثم اضغط «+ حصة» و«+ استراحة» وسيُملأ الوقت تلقائياً.",
            "पहला पीरियड भरें: समय और विषय। फिर «+ पीरियड» और «+ ब्रेक» दबाएँ — समय अपने आप भर जाएगा।"
        ),
        "lesson" to arrayOf("Урок", "Lesson", "Clase", "Cours", "Stunde", "Aula", "Lezione", "课程", "حصة", "पीरियड"),
        "break" to arrayOf("Перемена", "Break", "Recreo", "Pause", "Pause", "Intervalo", "Pausa", "课间", "استراحة", "ब्रेक"),
        "subject" to arrayOf("Предмет", "Subject", "Asignatura", "Matière", "Fach", "Disciplina", "Materia", "科目", "المادة", "विषय"),
        "hw_opt" to arrayOf("ДЗ (необязательно)", "Homework (optional)", "Deberes (opcional)", "Devoirs (facultatif)", "Hausaufgaben (optional)", "Lição de casa (opcional)", "Compiti (facoltativo)", "作业（可选）", "الواجب (اختياري)", "होमवर्क (वैकल्पिक)"),
        "add_l" to arrayOf("+ урок", "+ lesson", "+ clase", "+ cours", "+ Stunde", "+ aula", "+ lezione", "+ 课程", "+ حصة", "+ पीरियड"),
        "add_b" to arrayOf("+ перемена", "+ break", "+ recreo", "+ pause", "+ Pause", "+ intervalo", "+ pausa", "+ 课间", "+ استراحة", "+ ब्रेक"),
        "copy" to arrayOf("Копировать на Пн–Пт", "Copy to Mon–Fri", "Copiar a lun–vie", "Copier sur lun–ven", "Auf Mo–Fr kopieren", "Copiar para seg–sex", "Copia su lun–ven", "复制到周一至周五", "نسخ إلى الاثنين–الجمعة", "सोम–शुक्र पर कॉपी करें"),
        "copied" to arrayOf("Скопировано на Пн–Пт", "Copied to Mon–Fri", "Copiado a lun–vie", "Copié sur lun–ven", "Auf Mo–Fr kopiert", "Copiado para seg–sex", "Copiato su lun–ven", "已复制到周一至周五", "تم النسخ إلى الاثنين–الجمعة", "सोम–शुक्र पर कॉपी हो गया"),
        "accent" to arrayOf("Цвет акцента", "Accent color", "Color de acento", "Couleur d'accent", "Akzentfarbe", "Cor de destaque", "Colore d'accento", "强调色", "لون التمييز", "एक्सेंट रंग"),
        "bgc" to arrayOf("Цвет фона", "Background color", "Color de fondo", "Couleur de fond", "Hintergrundfarbe", "Cor de fundo", "Colore di sfondo", "背景色", "لون الخلفية", "पृष्ठभूमि रंग"),
        "glass" to arrayOf("Liquid glass", "Liquid glass", "Liquid glass", "Liquid glass", "Liquid glass", "Liquid glass", "Liquid glass", "Liquid glass", "Liquid glass", "Liquid glass"),
        "lang" to arrayOf("Язык", "Language", "Idioma", "Langue", "Sprache", "Idioma", "Lingua", "语言", "اللغة", "भाषा"),
        "foot" to arrayOf(
            "Виджет: долгое нажатие на рабочий стол → Виджеты → Расписание. Нажатие на виджет открывает это окно.",
            "Widget: long-press the home screen → Widgets → Schedule. Tapping the widget opens this screen.",
            "Widget: mantén pulsado el escritorio → Widgets → Horario. Al tocar el widget se abre esta pantalla.",
            "Widget : appui long sur l'écran d'accueil → Widgets → Emploi du temps. Toucher le widget ouvre cet écran.",
            "Widget: Startbildschirm lange drücken → Widgets → Stundenplan. Ein Tippen auf das Widget öffnet diesen Bildschirm.",
            "Widget: pressione e segure a tela inicial → Widgets → Horário. Tocar no widget abre esta tela.",
            "Widget: tieni premuta la schermata Home → Widget → Orario. Toccando il widget si apre questa schermata.",
            "小组件：长按桌面 → 小组件 → 课程表。点击小组件即可打开此页面。",
            "الأداة: اضغط مطولاً على الشاشة الرئيسية ← الأدوات ← الجدول الدراسي. اضغط على الأداة لفتح هذه الشاشة.",
            "विजेट: होम स्क्रीन पर देर तक दबाएँ → विजेट → समय सारणी। विजेट पर टैप करने से यह स्क्रीन खुलती है।"
        ),
        "cls_title" to arrayOf("Задания из Google Classroom", "Google Classroom tasks", "Tareas de Google Classroom", "Devoirs Google Classroom", "Google-Classroom-Aufgaben", "Tarefas do Google Classroom", "Compiti di Google Classroom", "Google Classroom 作业", "مهام Google Classroom", "Google Classroom के कार्य"),
        "cls_perm" to arrayOf("Разрешить доступ к календарю", "Allow calendar access", "Permitir acceso al calendario", "Autoriser l'accès au calendrier", "Kalenderzugriff erlauben", "Permitir acesso à agenda", "Consenti accesso al calendario", "允许访问日历", "السماح بالوصول إلى التقويم", "कैलेंडर एक्सेस की अनुमति दें"),
        "cls_none" to arrayOf(
            "Заданий не найдено. Открой Google Календарь и нажми «Обновить».",
            "No tasks found. Open Google Calendar and tap “Refresh”.",
            "No hay tareas. Abre Google Calendar y pulsa «Actualizar».",
            "Aucun devoir trouvé. Ouvre Google Agenda et appuie sur « Actualiser ».",
            "Keine Aufgaben gefunden. Öffne Google Kalender und tippe auf „Aktualisieren“.",
            "Nenhuma tarefa encontrada. Abra o Google Agenda e toque em «Atualizar».",
            "Nessun compito trovato. Apri Google Calendar e tocca «Aggiorna».",
            "没有找到作业。请打开 Google 日历并点击“刷新”。",
            "لم يتم العثور على مهام. افتح تقويم Google واضغط «تحديث».",
            "कोई कार्य नहीं मिला। Google कैलेंडर खोलें और «रीफ़्रेश» दबाएँ।"
        ),
        "cls_info" to arrayOf(
            "Задание появится под уроком, если название урока входит в название класса или задания. ДЗ, вписанное вручную, важнее.",
            "A task appears under a lesson if the lesson name is part of the class or task name. Manually typed homework takes priority.",
            "La tarea aparece bajo la clase si el nombre de la clase está en el nombre del curso o la tarea. Los deberes escritos a mano tienen prioridad.",
            "Un devoir apparaît sous le cours si le nom du cours figure dans le nom de la classe ou du devoir. Les devoirs saisis à la main sont prioritaires.",
            "Eine Aufgabe erscheint unter der Stunde, wenn der Fachname im Namen des Kurses oder der Aufgabe vorkommt. Von Hand eingetragene Hausaufgaben haben Vorrang.",
            "Uma tarefa aparece na aula se o nome da aula fizer parte do nome da turma ou da tarefa. Lições digitadas à mão têm prioridade.",
            "Un compito appare sotto la lezione se il nome della lezione fa parte del nome della classe o del compito. I compiti scritti a mano hanno la priorità.",
            "如果课程名称包含在班级或作业名称中，作业会显示在该课程下。手动填写的作业优先显示。",
            "تظهر المهمة تحت الحصة إذا كان اسم الحصة جزءاً من اسم الصف أو المهمة. الواجب المكتوب يدوياً له الأولوية.",
            "यदि पीरियड का नाम क्लास या कार्य के नाम में शामिल है तो कार्य उस पीरियड के नीचे दिखता है। हाथ से लिखा होमवर्क पहले दिखता है।"
        ),
        "none_today" to arrayOf("Сегодня уроков нет", "No lessons today", "Hoy no hay clases", "Pas de cours aujourd'hui", "Heute kein Unterricht", "Hoje não há aulas", "Oggi nessuna lezione", "今天没有课", "لا توجد حصص اليوم", "आज कोई पीरियड नहीं"),
        "next" to arrayOf("Следующий урок:", "Next lesson:", "Próxima clase:", "Prochain cours :", "Nächste Stunde:", "Próxima aula:", "Prossima lezione:", "下一节课：", "الحصة التالية:", "अगला पीरियड:"),
        "now" to arrayOf("Идёт урок %d", "Lesson %d in progress", "Clase %d en curso", "Cours %d en cours", "Stunde %d läuft", "Aula %d em andamento", "Lezione %d in corso", "第%d节课进行中", "الحصة %d جارية", "पीरियड %d चल रहा है"),
        "till_end" to arrayOf("До конца:", "Until end:", "Hasta el final:", "Jusqu'à la fin :", "Bis zum Ende:", "Até o fim:", "Fino alla fine:", "距离下课：", "حتى النهاية:", "समाप्ति तक:"),
        "before" to arrayOf("До начала уроков", "Before lessons", "Antes de las clases", "Avant les cours", "Vor dem Unterricht", "Antes das aulas", "Prima delle lezioni", "上课前", "قبل الحصص", "पीरियड शुरू होने से पहले"),
        "recess" to arrayOf("Перемена", "Break", "Recreo", "Pause", "Pause", "Intervalo", "Pausa", "课间", "استراحة", "ब्रेक"),
        "first" to arrayOf("Первый урок:", "First lesson:", "Primera clase:", "Premier cours :", "Erste Stunde:", "Primeira aula:", "Prima lezione:", "第一节课：", "الحصة الأولى:", "पहला पीरियड:"),
        "in" to arrayOf("через %s", "in %s", "en %s", "dans %s", "in %s", "em %s", "tra %s", "还有 %s", "بعد %s", "%s में"),
        "over" to arrayOf("Уроки закончились", "Lessons are over", "Clases terminadas", "Cours terminés", "Unterricht beendet", "Aulas encerradas", "Lezioni finite", "今天的课结束了", "انتهت الحصص", "पीरियड खत्म हो गए"),
        "g_night" to arrayOf("Доброй ночи", "Good night", "Buenas noches", "Bonne nuit", "Gute Nacht", "Boa noite", "Buonanotte", "晚安", "تصبح على خير", "शुभ रात्रि"),
        "g_morning" to arrayOf("Доброе утро", "Good morning", "Buenos días", "Bonjour", "Guten Morgen", "Bom dia", "Buongiorno", "早上好", "صباح الخير", "शुभ प्रभात"),
        "g_day" to arrayOf("Добрый день", "Good afternoon", "Buenas tardes", "Bon après-midi", "Guten Tag", "Boa tarde", "Buon pomeriggio", "下午好", "مساء الخير", "नमस्ते"),
        "g_eve" to arrayOf("Добрый вечер", "Good evening", "Buenas noches", "Bonsoir", "Guten Abend", "Boa noite", "Buonasera", "晚上好", "مساء الخير", "शुभ संध्या"),
        "add_in_app" to arrayOf("Добавь уроки в приложении", "Add lessons in the app", "Añade clases en la app", "Ajoute des cours dans l'appli", "Stunden in der App hinzufügen", "Adicione aulas no app", "Aggiungi lezioni nell'app", "请在应用中添加课程", "أضف الحصص في التطبيق", "ऐप में पीरियड जोड़ें"),
        "hw" to arrayOf("ДЗ: ", "HW: ", "Deberes: ", "Devoirs : ", "HA: ", "Lição: ", "Compiti: ", "作业：", "الواجب: ", "होमवर्क: "),
        "tomorrow" to arrayOf("завтра", "tomorrow", "mañana", "demain", "morgen", "amanhã", "domani", "明天", "غداً", "कल"),
        "week" to arrayOf("через неделю", "in a week", "en una semana", "dans une semaine", "in einer Woche", "em uma semana", "tra una settimana", "一周后", "بعد أسبوع", "एक हफ्ते में"),
        "at" to arrayOf(" в ", " at ", " a las ", " à ", " um ", " às ", " alle ", " ", " ", " "),
        "hr" to arrayOf("ч.", "h", "h", "h", "Std.", "h", "h", "小时", "ساعة", "घं."),
        "min" to arrayOf("мин", "min", "min", "min", "Min.", "min", "min", "分钟", "دقيقة", "मिनट"),
        "days" to arrayOf(
            "Вс,Пн,Вт,Ср,Чт,Пт,Сб",
            "Sun,Mon,Tue,Wed,Thu,Fri,Sat",
            "Dom,Lun,Mar,Mié,Jue,Vie,Sáb",
            "Dim,Lun,Mar,Mer,Jeu,Ven,Sam",
            "So,Mo,Di,Mi,Do,Fr,Sa",
            "Dom,Seg,Ter,Qua,Qui,Sex,Sáb",
            "Dom,Lun,Mar,Mer,Gio,Ven,Sab",
            "周日,周一,周二,周三,周四,周五,周六",
            "الأحد,الاثنين,الثلاثاء,الأربعاء,الخميس,الجمعة,السبت",
            "रवि,सोम,मंगल,बुध,गुरु,शुक्र,शनि"
        )
    )

    fun t(c: Context, k: String): String {
        val a = m[k] ?: return k
        return a[Store.lang(c).coerceIn(0, a.size - 1)]
    }
}
