# TikLike — кликер в стиле TikTok

Тапаешь по сердечку — растут лайки. Покупаешь апгрейды, копится авто-доход.
Прогресс сохраняется. Долгое нажатие по названию **TikLike** — сброс прогресса.

## Как получить APK (сборка в GitHub Actions)

1. Зайди на github.com → **New repository** → имя `TikLike`, Public или Private → Create.
2. В репозитории: **Add file → Upload files**. Перетащи туда **всё содержимое папки `TikLike`**
   (папку `app`, папку `.github`, файлы `build.gradle`, `settings.gradle`, `gradle.properties`, `README.md`).
   Важно: папка `.github` должна оказаться в корне репозитория — тогда сборка запустится сама.
3. Вкладка **Actions** → сборка «Build APK». Ждёшь 3–5 минут.
4. Открываешь сборку → внизу раздел **Artifacts** → скачиваешь `TikLike-debug-apk.zip`.
5. Распаковываешь, ставишь `app-debug.apk` (разреши установку из неизвестных источников).

Если сборка не стартовала сама: Actions → Build APK → **Run workflow**.

## Что внутри

- `app/src/main/java/com/narezany/tiklike/MainActivity.java` — вся логика
- `app/src/main/res/` — вёрстка, цвета, строки, иконка
- `.github/workflows/build.yml` — автосборка APK

## Апгрейды

- 👆 Сила тапа — +1 к тапу
- ⚡ Авто-лайки — +1 лайк/сек
- 🚀 Вирусный пост — ×2 к тапу и авто-лайкам
