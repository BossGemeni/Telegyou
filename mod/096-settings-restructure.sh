#!/bin/bash
# 096-settings-restructure.sh — перестройка вкладок настроек (Вариант 1, одобрен пользователем):
#   док: Главная / Удалённые / Оформление / Ещё
#   Главная  = версия/обновления/поиск + плитки-ссылки (Удалённые, Оформление, Ещё, Плагины, Статистика) + виджет питомца
#   Удалённые = старая вкладка 1 + весь архив из старой вкладки 3 (уведомления, матрица, поиск, фильтры, список)
#              + кнопки «Настройки архива» / «Полный архив»; свитчи «Защиты» уже были здесь (призрак/вид/сохранять)
#   Оформление = старая вкладка 2 (аватар/цвет/фон/снег/гирлянда) + карточки Стиль и чаты / Дизайн / Иконка / Баннер
#   Ещё       = Языки, Кто печатает, Расшифровка, Плагины, Питомец, Прокси, Статистика, Квесты,
#              Секунды везде, Панель владельца, Канал/Чат
# Фикс битых ссылок: «Все настройки» → таб «Ещё» (кейс more в мосте мёртв с 085);
#   «Статистика» → возврат кейса stats в мост (TelegyouStatsFragment); поиск ведёт к настройке (gotoSetting/gotoSub).
# Работает ПОСЛЕ 095 по финальным index.html и TelegyouWebFragment.java. Идемпотентен (маркер).
set -e
cd "$(dirname "$0")/.."

python3 - <<'PY'
import re

H = 'TMessagesProj/src/main/assets/telegyou/index.html'
W = 'TMessagesProj/src/main/java/org/telegram/ui/TelegyouWebFragment.java'

h = open(H, encoding='utf-8').read()
if 'telegyou:restructure' in h:
    print('096: index.html уже перестроен')
else:
    def must(s, sub, n=1, label=''):
        c = s.count(sub)
        assert c == n, '096 anchor [%s] %r: count=%d expected=%d' % (label, sub[:70], c, n)
        return c

    def block_end(s, i):
        """Конец html-блока, начинающегося с '<div' в позиции i (или раньше — ищет первый '<div')."""
        j = s.find('<div', i)
        assert j != -1, '096 block_end: no <div'
        depth = 0
        k = j
        while True:
            no = s.find('<div', k + 1)
            nc = s.find('</div', k + 1)
            assert nc != -1, '096 block_end: unclosed'
            if no != -1 and no < nc:
                depth += 1
                k = no
            else:
                depth -= 1
                k = nc
                if depth == 0:
                    end = s.find('>', k) + 1
                    if s[end:end + 1] == '\n':
                        end += 1
                    return end

    def cut_block(s, marker):
        i = s.find(marker)
        assert i >= 0, '096 cut: marker not found: ' + marker[:70]
        end = block_end(s, i)
        return s[:i] + s[end:], s[i:end]

    # ---------- 1. вырезать куски старой вкладки 3 (архив) ДО её перезаписи ----------
    t3s = h.find('} else if (state.tab === 3) {')
    t3e = h.find('function tgyTick()')
    assert t3s != -1 and t3e != -1 and t3s < t3e, '096: tab3 bounds'
    tab3 = h[t3s:t3e]

    mc = re.search(r'    const cats = \[[^\n]*\];\n', tab3)
    assert mc, '096: cats line'
    cats_line = mc.group(0)

    ns = tab3.find('      <div class="card switch-row" onclick="toggleArchiveNotify()">')
    mi = tab3.find('${archMatrixHTML()}')
    assert ns != -1 and mi != -1 and ns < mi, '096: notify/matrix order'
    ms = tab3.rfind('\n', 0, mi) + 1
    notify_block = tab3[ns:ms]
    me = tab3.find('\n', mi) + 1
    matrix_line = tab3[ms:me]

    ss = tab3.find('      <input class="dev-input"')
    sm = '      <div id="archive-list">${archiveListHTML()}</div>'
    se = tab3.find(sm)
    assert ss != -1 and se != -1 and ns < ss < se, '096: search/list bounds'
    se_end = se + len(sm)
    if tab3[se_end:se_end + 1] == '\n':
        se_end += 1
    search_block = tab3[ss:se_end]
    assert 'attachArchiveSwipe' not in search_block, '096: search_block leaked swipe'

    # ---------- 2. tab0: вырезать переносимые блоки ----------
    # Секунды → Ещё
    h, seconds_row = cut_block(h, "      <div class=\"card switch-row\" onclick=\"toggleSeconds()\">")
    # Панель владельца → Ещё (шаблон-выражение, свой разбор)
    oi = h.find('      ${state.isOwner')
    assert oi != -1, '096: owner row'
    oe = h.find(": ''}", oi)
    assert oe != -1, '096: owner end'
    oe = h.find('\n', oe) + 1
    owner_row = h[oi:oe]
    h = h[:oi] + h[oe:]
    # Канал/Чат → Ещё (два одинаковых маркера)
    h, ch1 = cut_block(h, '      <div class="card channel-card">')
    h, ch2 = cut_block(h, '      <div class="card channel-card">')
    # Убрать с главной: прокси-строка, сетки security/appearance, banner/lang, typing/voice
    h, _ = cut_block(h, '      <div class="card row-card" onclick="nativeOpen(\'proxy\')">')
    h, _ = cut_block(h, "      <div class=\"grid-2\">\n        <div class=\"tile-card\" onclick=\"nativeOpen('security')\">")
    h, _ = cut_block(h, "      <div class=\"grid-2\">\n        <div class=\"tile-card\" onclick=\"nativeOpen('banner')\">")
    h, _ = cut_block(h, "      <div class=\"grid-2\">\n        <div class=\"tile-card\" onclick=\"nativeOpen('typing')\">")

    # ---------- 3. tab0: переименовать плитки + вставить плитку Статистика после питомца ----------
    must(h, "<div class=\"tile-title\">${T('Внешний вид')}</div>\n            <p class=\"subtext\">${T('Аватар и цвета')}</p>", 1, 'tile-of')
    h = h.replace(
        "<div class=\"tile-title\">${T('Внешний вид')}</div>\n            <p class=\"subtext\">${T('Аватар и цвета')}</p>",
        "<div class=\"tile-title\">${T('Оформление')}</div>\n            <p class=\"subtext\">${T('Цвета, эффекты и стиль')}</p>", 1)
    must(h, "<div class=\"tile-title\">${T('Архив')}</div>", 1, 'tile-eshche')
    h = h.replace("<div class=\"tile-title\">${T('Архив')}</div>",
                  "<div class=\"tile-title\">${T('Ещё')}</div>", 1)
    must(h, "<p class=\"subtext\">${T('Сохранённые копии')}</p>", 1, 'tile-eshche-sub')
    h = h.replace("<p class=\"subtext\">${T('Сохранённые копии')}</p>",
                  "<p class=\"subtext\">${T('Все остальные настройки')}</p>", 1)

    pi = h.find('      <div class="card" onclick="nativeOpen(\'pet\')" style="cursor:pointer;">')
    assert pi != -1, '096: pet card'
    pend = block_end(h, pi)
    stats_row = (
        '      <div class="card row-card" onclick="nativeOpen(\'stats\')">\n'
        '        <div class="icon-badge" style="margin:0;">\U0001f4ca</div>\n'
        '        <div><div class="tile-title">${T(\'Статистика\')}</div>'
        '<p class="subtext">${T(\'Активность и цифры\')}</p></div>\n'
        '      </div>\n')
    h = h[:pend] + stats_row + h[pend:]

    # ---------- 4. tab1 (Удалённые): cats + архив + кнопки + swipe ----------
    mobj = '    const mObj = MARKS.find(m => m.id === state.deletedMark) || MARKS[0];\n    const markPrefix'
    must(h, mobj, 1, 'tab1 mObj')
    h = h.replace(mobj, cats_line + mobj, 1)

    buttons = (
        '      <div style="display:flex;gap:8px;margin-bottom:12px;">\n'
        '        <button class="swatch-btn" style="flex:1;" onclick="nativeOpen(\'archive_settings\')">Настройки архива</button>\n'
        '        <button class="swatch-btn" style="flex:1;" onclick="nativeOpen(\'archive\')">Полный архив</button>\n'
        '      </div>\n')
    label = '      <div class="section-label">Список архива</div>\n'
    tab1_new = notify_block + matrix_line + buttons + label + search_block
    a1 = '\n    `;\n  } else if (state.tab === 2) {'
    must(h, a1, 1, 'tab1 close')
    h = h.replace(a1, '\n' + tab1_new + '    `;\n    attachArchiveSwipe();\n  } else if (state.tab === 2) {', 1)

    # ---------- 5. tab2 (Оформление): заголовок + карточки разделов ----------
    must(h, '<h2 style="margin:0 0 4px;font-size:22px;">Внешний вид</h2>', 1, 'tab2 h2')
    h = h.replace('<h2 style="margin:0 0 4px;font-size:22px;">Внешний вид</h2>',
                  '<h2 style="margin:0 0 4px;font-size:22px;">Оформление</h2>', 1)
    must(h, '<p class="subtext">Аватар, цвет и фон — всё сразу.</p>', 1, 'tab2 sub')
    h = h.replace('<p class="subtext">Аватар, цвет и фон — всё сразу.</p>',
                  '<p class="subtext">Аватар, цвет, фон и эффекты.</p>', 1)

    def tile(onclick, emoji, title, sub):
        return (
            '        <div class="tile-card" onclick="%s">\n'
            '          <div style="font-size:28px;">%s</div>\n'
            '          <div>\n'
            '            <div class="tile-title">${T(\'%s\')}</div>\n'
            '            <p class="subtext">${T(\'%s\')}</p>\n'
            '          </div>\n'
            '        </div>\n' % (onclick, emoji, title, sub))

    def grid(t1, t2):
        return '      <div class="grid-2">\n' + t1 + t2 + '      </div>\n'

    tab2_new = (
        '      <div class="section-label">Стиль и разделы</div>\n'
        + grid(tile("nativeOpen('appearance')", '\U0001f3a8', 'Стиль и чаты', 'Нативные цвета, тема, снег'),
               tile("nativeOpen('design')", '\U0001f9f1', 'Дизайн', 'Стиль интерфейса, тема, панель'))
        + grid(tile("nativeOpen('icon')", '✳️', 'Иконка', 'Значок приложения'),
               tile("nativeOpen('banner')", '\U0001f5bc️', 'Баннер', 'Картинка в профиле')))
    a2 = '\n    `;\n  } else if (state.tab === 3) {'
    must(h, a2, 1, 'tab2 close')
    h = h.replace(a2, '\n' + tab2_new + '    `;\n  } else if (state.tab === 3) {', 1)

    # ---------- 6. tab3 → «Ещё» ----------
    t3s = h.find('} else if (state.tab === 3) {')
    t3e = h.find('function tgyTick()')
    assert t3s != -1 and t3e != -1 and t3s < t3e, '096: tab3 bounds 2'
    body = (
        '      <div class="back-row">${backButton()}</div>\n'
        '      <div class="card">\n'
        '        <h2 style="margin:0 0 4px;font-size:22px;">${T(\'Ещё\')}</h2>\n'
        '        <p class="subtext">${T(\'Языки, плагины, статистика и мелочи\')}</p>\n'
        '      </div>\n'
        + grid(tile("nativeOpen('language')", '\U0001f30d', 'Языки', 'Больше 50 языков'),
               tile("nativeOpen('typing')", '\U0001f4ac', 'Кто печатает', 'Подсказка, когда тебе пишут'))
        + grid(tile("nativeOpen('voice')", '\U0001f399️', 'Расшифровка', 'Голос в текст: Telegyou'),
               tile("nativeOpen('quests')", '\U0001f3c6', 'Квесты', 'Награды за активность'))
        + grid(tile("nativeOpen('plugins')", '\U0001f9e9', 'Плагины', 'exteraGram'),
               tile("nativeOpen('pet')", '\U0001f43e', 'Питомец', 'Милый питомец на главной'))
        + grid(tile("nativeOpen('proxy')", '\U0001f310', 'Прокси', 'Бесплатный прокси Telegram'),
               tile("nativeOpen('stats')", '\U0001f4ca', 'Статистика', 'Активность и цифры'))
        + seconds_row
        + owner_row
        + ch1
        + ch2)
    new_t3 = ('} else if (state.tab === 3) {\n'
              '    screen.innerHTML = `\n'
              + body +
              '    `;\n'
              '  }\n'
              '}\n\n')
    h = h[:t3s] + new_t3 + h[t3e:]

    # ---------- 7. док: подписи, dockNames, иконка «Ещё», маркер ----------
    must(h, '<span>Внешний вид</span>', 1, 'dock span of')
    h = h.replace('<span>Внешний вид</span>', '<span>Оформление</span>', 1)
    must(h, '<span>Архив</span>', 1, 'dock span eshche')
    h = h.replace('<span>Архив</span>', '<span>Ещё</span>', 1)
    dn = "const dockNames = ['Главная', 'Удалённые', 'Внешний вид', 'Архив'];"
    must(h, dn, 1, 'dockNames')
    h = h.replace(dn,
                  "// telegyou:restructure\nconst dockNames = ['Главная', 'Удалённые', 'Оформление', 'Ещё'];", 1)
    svg_old = ('<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" '
               'stroke-width="2"><rect x="3" y="4" width="18" height="4" rx="1"/>'
               '<path d="M5 8v11a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8"/>'
               '<path d="M12 12v5M9.5 14.5h5"/></svg>')
    must(h, svg_old, 1, 'dock svg eshche')
    svg_new = ('<svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">'
               '<circle cx="6" cy="12" r="1.8"/><circle cx="12" cy="12" r="1.8"/>'
               '<circle cx="18" cy="12" r="1.8"/></svg>')
    h = h.replace(svg_old, svg_new, 1)

    # ---------- 8. реестр поиска + переход к настройке ----------
    helpers = (
        'function gotoSetting(tab, needle) {\n'
        '  state.subView = null;\n'
        '  switchTab(tab);\n'
        '  setTimeout(function () {\n'
        "    var els = document.querySelectorAll('#screen .switch-row, #screen .section-label, #screen .tile-card, #screen .row-card, #screen .card');\n"
        '    for (var i = 0; i < els.length; i++) {\n'
        "      if ((els[i].textContent || '').indexOf(needle) !== -1) {\n"
        '        els[i].scrollIntoView({ block: \'center\' });\n'
        "        els[i].style.outline = '2px solid var(--accent)';\n"
        "        (function (el) { setTimeout(function () { el.style.outline = ''; }, 1600); })(els[i]);\n"
        '        break;\n'
        '      }\n'
        '    }\n'
        '  }, 80);\n'
        '}\n'
        'function gotoSub(tab, sub) {\n'
        '  state.tab = tab;\n'
        '  state.subView = sub;\n'
        '  saveState();\n'
        '  updateDockPill(tab);\n'
        '  render();\n'
        '}\n'
        '\n')
    reg = (
        'var SETTINGS_INDEX = [\n'
        "  { t: 'Снег', s: 'полноэкранные снежинки, зимний эффект', k: 'снег зима snow', go: function(){ gotoSetting(2, 'Падающий снег'); } },\n"
        "  { t: 'Гирлянда', s: 'праздничные огни на экране', k: 'гирлянда новогодние огни', go: function(){ gotoSetting(2, 'Гирлянда'); } },\n"
        "  { t: 'Цвета и фон', s: 'палитра и фон приложения', k: 'цвет фон палитра', go: function(){ gotoSetting(2, 'ЦВЕТ'); } },\n"
        "  { t: 'Стиль и чаты', s: 'нативное оформление чатов', k: 'стиль чаты тема', go: function(){ nativeOpen('appearance'); } },\n"
        "  { t: 'Дизайн', s: 'стиль интерфейса и тема', k: 'дизайн тема панель размытие', go: function(){ nativeOpen('design'); } },\n"
        "  { t: 'Иконка приложения', s: 'значок на рабочем столе', k: 'иконка значок', go: function(){ nativeOpen('icon'); } },\n"
        "  { t: 'Баннер профиля', s: 'картинка в профиле', k: 'баннер профиль', go: function(){ nativeOpen('banner'); } },\n"
        "  { t: 'Языки', s: 'больше 50 языков интерфейса', k: 'язык перевод', go: function(){ nativeOpen('language'); } },\n"
        "  { t: 'Кто печатает', s: 'подсказка, когда тебе пишут', k: 'печатает набирает', go: function(){ nativeOpen('typing'); } },\n"
        "  { t: 'Расшифровка голоса', s: 'голос в текст: Telegyou', k: 'голос расшифровка аудио', go: function(){ nativeOpen('voice'); } },\n"
        "  { t: 'Плагины', s: 'exteraGram', k: 'плагин', go: function(){ nativeOpen('plugins'); } },\n"
        "  { t: 'Питомец', s: 'милый питомец на главной', k: 'питомец зверь', go: function(){ nativeOpen('pet'); } },\n"
        "  { t: 'Прокси', s: 'бесплатный прокси Telegram', k: 'прокси', go: function(){ nativeOpen('proxy'); } },\n"
        "  { t: 'Статистика', s: 'активность и цифры', k: 'статистика цифры', go: function(){ nativeOpen('stats'); } },\n"
        "  { t: 'Квесты', s: 'награды за активность', k: 'квест награда', go: function(){ nativeOpen('quests'); } },\n"
        "  { t: 'Режим призрака', s: 'призрак в списке чатов', k: 'призрак невидимость ghost', go: function(){ gotoSub(1, 'ghost'); } },\n"
        "  { t: 'Вид удалённых', s: 'пометка и прозрачность', k: 'пометка прозрачность удалённые', go: function(){ gotoSub(1, 'deletedView'); } },\n"
        "  { t: 'Сохранять удалённые', s: 'копии и сгорающие чаты', k: 'сохранять копии сгорание', go: function(){ gotoSetting(1, 'Сохранять'); } },\n"
        "  { t: 'Уведомления мода', s: 'последние события', k: 'уведомления', go: function(){ openNotifications(); } },\n"
        "  { t: 'Настройки архива чатов', s: 'что сохранять и о чём уведомлять', k: 'архив настройки', go: function(){ nativeOpen('archive_settings'); } },\n"
        "  { t: 'Архив удалённых', s: 'список и поиск', k: 'архив список', go: function(){ switchTab(1); } },\n"
        "  { t: 'Все настройки', s: 'остальные разделы', k: 'все настройки ещё', go: function(){ switchTab(3); } },\n"
        "  { t: 'Секунды везде', s: 'секунды в статусах', k: 'секунды время', go: function(){ gotoSetting(3, 'Секунды'); } },\n"
        "  { t: 'Панель владельца', s: 'бейджи и проверка', k: 'админ бейдж владельца', go: function(){ nativeOpen('badges'); } },\n"
        "  { t: 'Админ-панель', s: 'скрытые разработчика', k: 'админ admin панель', go: function(){ nativeOpen('admin'); } }\n"
        '];')
    a = 'var SETTINGS_INDEX = ['
    must(h, a, 1, 'registry start')
    st = h.find(a)
    en = h.find('\n];', st)
    assert en != -1, '096: registry end'
    en += len('\n];')
    h = h[:st] + helpers + reg + h[en:]

    open(H, 'w', encoding='utf-8').write(h)
    print('096: index.html перестроен (док=Главная/Удалённые/Оформление/Ещё, архив→таб1, Ещё→таб3, реестр обновлён)')

# ---------- мост: кейс stats ----------
w = open(W, encoding='utf-8').read()
if '"stats".equals(page)' in w:
    print('096: bridge stats case уже есть')
else:
    m = re.search(r'([ \t]*)\} else if \("channel"\.equals\(page\)\) \{', w)
    assert m, '096: channel anchor в мосте не найден'
    ind = m.group(1)
    ls = w.rfind('\n', 0, m.start()) + 1
    ins = ('%s} else if ("stats".equals(page)) {\n'
           '%s    presentFragment(new TelegyouStatsFragment());\n') % (ind, ind)
    w = w[:ls] + ins + w[ls:]
    open(W, 'w', encoding='utf-8').write(w)
    print('096: bridge +stats case (TelegyouStatsFragment)')
PY
