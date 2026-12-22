# Игра «Перископ» (`ru.arcade.morskoyboy`)

Ретро-аркада по мотивам игрового автомата «Морской бой» (1980).

## Структура проекта
- `www/index.html` — исходный код игры (графика, звуки, логика, вызовы рекламы).
- `android/app/src/main/java/ru/arcade/morskoyboy/MainActivity.java` — полноэкранный режим и мост Yandex Mobile Ads SDK.
- `android/app/build.gradle` — версия приложения (`versionCode`, `versionName`) и конфигурация релизной подписи.
- `android/keystore.properties` — путь и пароль от ключа подписи (НЕ выкладывать в публичный Git!).
- `keystore/periscope-release.jks` — личный ключ подписи приложения (НЕ выкладывать в публичный Git!).
- `assets/icon-512.png` — иконка 512×512 для RuStore.
- `screenshots/` — скриншоты 1920×1080 (`1_day_16x9.png`, `2_night_16x9.png`, `3_storm_16x9.png`).

## Чек-лист после одобрения в RuStore (выпуск версии 1.0.1)
1. Скопировать ссылку на игру из каталога RuStore и добавить приложение в кабинете РСЯ (`https://yandex.ru`).
2. Создать 2 блока в РСЯ:
   - Баннер 320×50 → получить `R-M-XXXXXXX-1`
   - Вознаграждение (Rewarded) → получить `R-M-XXXXXXX-2`
3. В файле `android/app/src/main/java/ru/arcade/morskoyboy/MainActivity.java` заменить:
   - `demo-banner-yandex` → `R-M-XXXXXXX-1`
   - `demo-rewarded-yandex` → `R-M-XXXXXXX-2`
4. В файле `android/app/build.gradle` увеличить `versionCode 1` → `versionCode 2` и `versionName "1.0"` → `versionName "1.0.1"`.
5. Собрать новый релизный APK:
   ```bash
   cd ~/MyGames/morskoy-boy && npx cap sync android && cd android && ./gradlew assembleRelease -Dorg.gradle.java.home=/usr/lib/jvm/java-21-openjdk-amd64
   ```
6. Загрузить `android/app/build/outputs/apk/release/app-release.apk` как новую версию в RuStore Консоли.
