package dev.pvpclient;

public enum Module {
    FPS("FPS", true),
    CPS("CPS", true),
    PING("Пинг", true),
    COORDS("Координаты", true),
    KEYSTROKES("Нажатия клавиш", true),
    ARMOR("Броня", true),
    EFFECTS("Эффекты", true),
    TOGGLE_SPRINT("Авто-спринт", false),
    ZOOM("Zoom (клавиша C)", true),
    FULLBRIGHT("Fullbright", false),
    CROSSHAIR("Свой прицел", false),
    HIT_COLOR("Цвет удара", true),
    ITEM_SIZE("Размер предметов", true),
    CLOCK("Часы", false),
    DIRECTION("Направление", false),
    SPEED("Скорость", false),
    SERVER("IP сервера", false),
    MEMORY("Память (RAM)", false),
    SESSION("Время игры", false),
    DAY("Игровой день", false),
    BIOME("Биом", false),
    LIGHT("Освещение", false),
    HELD_ITEM("Прочность в руке", true),
    COUNTERS("Счётчик расходников", true),
    COMBO("Комбо", true),
    REACH("Дистанция удара", false),
    NO_HURTCAM("Без тряски от урона", false),
    LOW_FIRE("Низкий огонь", false),
    NO_SCOREBOARD("Скрыть скорборд", false),
    NO_BOSSBAR("Скрыть боссбар", false),
    NO_RAIN("Без дождя", false),
    LOW_HANDS("Опущенные руки", false),
    TARGET_ARMOR("Броня противника", false),
    ARMOR_WARN("Броня ломается!", true),
    LOW_HP("Мало здоровья!", true),
    NO_TOTEM("Нет тотема в руке", false),
    ATTACK_CHARGE("Заряд удара", true),
    MACE_FALL("Высота падения (булава)", true),
    FREELOOK("Freelook (Alt)", false),
    BLOCK_INFO("Какой блок", false),
    AUTO_TEXT("Auto Text", true),
    BLOCK_OUTLINE("Обводка блока", false),
    NO_FOG("Без дальнего тумана", false),
    VIEW_MODEL("Позиция меча", false),
    STRETCH("Растяг экрана", false);

    public final String title;
    public final boolean byDefault;

    Module(String title, boolean byDefault) {
        this.title = title;
        this.byDefault = byDefault;
    }
}
