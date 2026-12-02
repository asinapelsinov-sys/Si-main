# Si-mine (Fabric 1.21.1)

Погода «Метель»: быстрый плотный снег, туман (видимость 6-10 блоков), тёмное небо, звук вьюги, урон от заморозки вне укрытия.
После окончания бури над инвентарём (action bar) появляется надпись «Кажется кончилось».
Нужен Fabric Loader 0.16+ и Fabric API.

## Сборка jar
GitHub: загрузите содержимое папки в репозиторий -> Actions -> build -> artifact `simine-jar`.
Локально: JDK 21 + Gradle 8.11+, `gradle build` -> build/libs/simine-1.0.0.jar.

## Команды
/blizzard start, /blizzard stop (оп-права).

## Настройки (src/main/java/com/example/simine/client/SiMineClient.java)
PARTICLES_PER_TICK, NEAR_PARTICLES - количество снега; скорость ветра - в методе spawn();
DARKNESS_RAIN / DARKNESS_THUNDER - затемнение неба.
Дальность тумана - FogRendererMixin.java (end = 8 +- 2 блока). Звук - assets/simine/sounds/blizzard_wind.ogg (можно заменить своим .ogg, моно).

## Версия 1.2
- Творческая вкладка «Пластинки Холода» с пластинкой (remorse - Fly Me To The Moon), играет в проигрывателе.
- Вкладка достижений Si-mine: «Буря мглою небо кроет» (пробыть в метели не меньше минуты и не умереть до её конца) и «Унеси меня...» (получить пластинку).
- Звук вьюги: assets/simine/sounds/blizzard_wind.ogg.

## Новое в 1.2.0
- Вкладка творческого инвентаря «Пластинки Холода» с пластинкой (remorse - Fly Me To The Moon).
- Вкладка достижений «Si-mine»: «Буря мглою небо кроет» (пережить метель: прожить в Верхнем мире
  не менее минуты до естественного конца метели и не умереть) и «Унеси меня...» (получить пластинку).
- Звук вьюги: assets/simine/sounds/blizzard_wind.ogg (ваш файл 11582.ogg).
