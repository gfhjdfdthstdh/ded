# Дед Притыка — Fabric 26.3

Проект мода `prityka` для Minecraft Java Edition 26.3.

## Требования
- JDK 25
- Gradle Wrapper 9.7.1 (загрузит Gradle при первом запуске)
- Fabric Loader 0.19.5+
- Fabric API 0.170.0+26.3

## Сборка
Выполните `gradle build` с установленным JDK 25. Готовый JAR появится в `build/libs/`.

## Этапы
1. Каркас проекта, ресурсы, `DedConfig`.
2. Сущность, модель и рендер.
3. FSM/AI: HIDING, PEERING, STALKING, ATTACK, FLEE, SABOTAGE.
4. Предметы, рецепты, лут, звуки, спавн и тестирование.

Сейчас опубликован этап 1; сущность и поведение ещё не реализованы.