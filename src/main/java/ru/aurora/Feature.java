package ru.aurora;

public enum Feature {
    INFO("FPS и координаты"), PING("Пинг"), DIRECTION("Направление"), CPS("Клики в секунду"),
    KEYS("Клавиши WASD"), ARMOR("Броня"), EFFECTS("Эффекты"), TOTEMS("Счётчик тотемов"),
    TARGET("Панель цели"), TARGET_RING("Кольцо цели"), CROSSHAIR("Доп. прицел"), HIT_MARKER("Метка удара"),
    HIT_PARTICLES("Частицы удара"), HIT_SOUND("Звук удара"), JUMP_CIRCLE("Круг прыжка"), TRAIL("След"),
    AURA("Аура игрока"), NIGHT_VISION("Ночное зрение"), AUTO_SPRINT("Автоспринт"), LOW_HP("Сигнал о здоровье"),
    CLOCK("Часы"), SESSION("Время сессии"), SPEED("Скорость"), MEMORY("Память"), DAY("Игровой день"),
    COMBO("Счётчик комбо"), DISTANCE("Дистанция до цели"), DURABILITY("Износ предмета"), ARROWS("Счётчик стрел"),
    GAPPLES("Счётчик яблок"), KILL_EFFECT("Эффект победы"), LAND_EFFECT("Эффект приземления"),
    ELYTRA_TRAIL("След элитры"), HEARTS("Сердца при ударе"), FLAMES("Пламя при ударе"), VIGNETTE("Цветная рамка"),
    SNOW("Снег вокруг"), CHERRY("Лепестки сакуры"), FIREFLIES("Светлячки"), SPARKS("Искры при ударе"),
    SOULS("Огонь душ при ударе"), NOTES("Ноты при ударе"), MAGIC("Магическая аура"), FIRE_STEPS("Огненные следы"),
    COMPASS("Компас сверху"), RAINBOW("Радужная надпись"), CINEMA("Киношные полосы"), BREAK_ALERT("Предмет скоро сломается"),
    BIOME("Биом"), LIGHT("Освещённость"), SATURATION("Насыщение"), NETHER("Координаты Незера"),
    SERVER("Адрес сервера"), HELD_COUNT("Всего предмета в руке");

    final String title;
    Feature(String title) { this.title = title; }
}
