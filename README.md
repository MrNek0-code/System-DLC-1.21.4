# SystemDLC Recovered (Fabric 1.21.11)

Порт клиента SystemDLC на Fabric **Minecraft 1.21.11** (Yarn mappings).

## Сборка

```bash
./gradlew build
```

Готовый jar: `build/libs/systemdlc-recovered-1.0.0+1.21.11.jar`.

Требования: JDK 21. CI собирает проект автоматически на каждый push (см. `.github/workflows/build.yml`).

## Запуск

```bash
./gradlew runClient
```

Мод client-only. Нативный мост (`native/windows-x86_64/systemdlc.dll`) подключается
на Windows (`-Dsystemdlc.native=true` по умолчанию). Для проверки чисто Java-пути на
других ОС задайте `-Dsystemdlc.native=false`.

## Конфигурация

Настройки и оффлайн-данные хранятся в `config/systemdlc/` (путь сохранён для
совместимости с версией 1.21.4).
