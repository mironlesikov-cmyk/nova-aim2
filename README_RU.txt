# NOVA AIM — Android project

Проект создаёт плавающую фиолетовую панель с локальными демонстрационными ползунками.

## Сборка
Откройте проект в Android Studio и дождитесь Gradle Sync, затем выберите:
Build → Build Bundle(s) / APK(s) → Build APK(s).

APK будет создан в:
`app/build/outputs/apk/debug/app-debug.apk`

Также workflow `.github/workflows/android.yml` собирает APK в GitHub Actions и публикует его как artifact `NOVA-AIM-APK`.

## Важно
Ползунки — только демонстрационные значения интерфейса. Приложение не подключается к Oxide или другим играм, не автоматизирует прицеливание и не изменяет управление/отдачу.
На Android нужно вручную разрешить приложению «Отображение поверх других окон».
