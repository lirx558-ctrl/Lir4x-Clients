# PvP Client (Fabric 1.21.11)

## Как получить .jar (без установки программ)
1. Создай репозиторий на github.com.
2. Загрузи в него ВСЁ содержимое папки, включая скрытую `.github`
   (если она не загрузилась: Add file -> Create new file -> `.github/workflows/build.yml`).
3. Вкладка Actions -> build -> дождись зелёной галочки -> скачай `pvpclient-jar`.
4. В архиве лежит `pvpclient-0.1.0.jar`.

На ПК: JDK 25 и Gradle 9.9.4, команда `gradle build`, результат в `build/libs/`.

## Установка
Fabric Loader для 1.21.11, затем в папку `mods`: этот мод и Fabric API.

Для FPS добавь готовые моды (версии под 1.21.11): Sodium, Lithium, FerriteCore,
ImmediatelyFast, Entity Culling.

## Управление
- Правый Shift: меню
- C: зум

Если сборка упала, скопируй красный текст ошибки из Actions.
