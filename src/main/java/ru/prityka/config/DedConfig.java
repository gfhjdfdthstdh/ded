package ru.prityka.config;

/**
 * Все балансные значения и интервалы собраны здесь, чтобы их было удобно менять.
 * В следующих этапах сюда будут добавлены настройки поведения и саботажа.
 */
public final class DedConfig {
    private DedConfig() {}

    // Характеристики существа
    public static final double MAX_HEALTH = 80.0;
    public static final double MOVEMENT_SPEED = 0.34;
    public static final double BASE_ATTACK_DAMAGE = 4.0;
    public static final double FOLLOW_RANGE = 40.0;
    public static final double KNOCKBACK_RESISTANCE = 0.15;
    public static final double IDLE_LOOK_RANGE = 32.0;

    // Блуждание, грибы и охота на мирных животных
    public static final int IDLE_WANDER_RADIUS = 9;
    public static final int IDLE_WANDER_INTERVAL_TICKS = 100;
    public static final double IDLE_WANDER_SPEED = 0.42;
    public static final int MUSHROOM_CHANCE_PER_TICK = 60;
    public static final int MUSHROOM_COOLDOWN_TICKS = 300;
    public static final int ANIMAL_RESCAN_TICKS = 30;
    public static final double ANIMAL_SEARCH_RADIUS = 18.0;
    public static final double ANIMAL_HUNT_SPEED = 0.95;
    public static final double ANIMAL_ATTACK_DAMAGE = 7.0;
    public static final int ANIMAL_ATTACK_COOLDOWN_TICKS = 24;

    // Редкое зелье отравления со спины
    public static final int POISON_CHANCE_PER_TICK = 420;
    public static final int POISON_COOLDOWN_TICKS = 1200;
    public static final double POISON_MIN_DISTANCE = 4.0;
    public static final double POISON_MAX_DISTANCE = 11.0;
    public static final double POISON_BEHIND_DOT = -0.35;
    public static final float POISON_THROW_SPEED = 0.95F;
    public static final float POISON_THROW_INACCURACY = 5.0F;

    // Гарантированное первое появление после входа игрока.
    public static final int FIRST_SPAWN_DELAY_TICKS = 1200;
    public static final int FIRST_SPAWN_MIN_DISTANCE = 18;
    public static final int FIRST_SPAWN_MAX_DISTANCE = 26;
    public static final int FIRST_SPAWN_SEARCH_ATTEMPTS = 32;
    public static final int FIRST_SPAWN_DUPLICATE_RADIUS = 48;

    // Дед не теряется, если игрок убежал далеко от места его появления.
    public static final double DISTANT_TELEPORT_TRIGGER_DISTANCE = 64.0;
    public static final int DISTANT_TELEPORT_MIN_DISTANCE = 18;
    public static final int DISTANT_TELEPORT_MAX_DISTANCE = 26;
    public static final int DISTANT_TELEPORT_SEARCH_ATTEMPTS = 64;
    public static final int DISTANT_TELEPORT_COOLDOWN_TICKS = 200;
    public static final double ENTITY_WIDTH = 0.85;
    public static final double ENTITY_HEIGHT = 2.2;
    public static final double ATTACK_DAMAGE_HEALTH_FRACTION = 0.50;

    // Редкие заряды ветра: один выстрел, затем случайная пауза 3–6 минут.
    public static final int WIND_CHARGE_MIN_COOLDOWN_TICKS = 3600;
    public static final int WIND_CHARGE_COOLDOWN_VARIANCE_TICKS = 3600;

    // Гигант уменьшается обратно после разрушения дома.
    public static final int GIANT_SHRINK_TICKS = 160;

    // Дистанции наблюдения и атаки (в блоках)
    public static final double HIDE_SEARCH_RADIUS = 32.0;
    public static final double PEEK_MIN_DISTANCE = 24.0;
    public static final double PEEK_MAX_DISTANCE = 32.0;
    public static final double ATTACK_DISTANCE = 6.0;
    public static final double UNWATCHED_ATTACK_DISTANCE = 10.0;
    public static final double TOTEM_KEEP_DISTANCE = 16.0;
    public static final double LOOK_DOT_THRESHOLD = 0.94;
    public static final int LOOK_AWAY_MIN_TICKS = 40;
    public static final int LOOK_AWAY_MAX_TICKS = 60;
    public static final int FSM_RESCAN_TICKS = 40;
    public static final int PEEK_WAIT_TICKS = 45;
    public static final int ATTACK_BOOST_TICKS = 14;
    public static final int ATTACK_HIT_TICK = 8;
    public static final int FLEE_MAX_TICKS = 100;
    public static final double FSM_MOVE_SPEED = 1.12;
    public static final double ATTACK_BOOST_SPEED = 1.35;
    public static final double ATTACK_JUMP_POWER = 0.55;
    public static final double ATTACK_HIT_DISTANCE = 4.0;
    public static final double ATTACK_KNOCKBACK = 2.8;
    public static final double TREE_HIDE_OFFSET = 1.15;

    // Свет и саботаж
    public static final int MAX_SAFE_LIGHT_LEVEL = 7;
    public static final double LIGHT_AVOID_RADIUS = 3.0;
    public static final double BED_TRIGGER_RADIUS = 64.0;
    public static final int SABOTAGE_MIN_INTERVAL_TICKS = 1200;
    public static final int SABOTAGE_MAX_INTERVAL_TICKS = 2400;
    public static final int TNT_FUSE_MIN_TICKS = 60;
    public static final int TNT_FUSE_MAX_TICKS = 80;
    public static final double SABOTAGE_START_DISTANCE = 64.0;
    public static final double SABOTAGE_APPROACH_DISTANCE = 5.0;
    public static final double TNT_SEARCH_RADIUS = 5.0;
    public static final double TNT_EXPLOSION_POWER = 4.0;
    public static final int SABOTAGE_COOLDOWN_AFTER_BED_TICKS = 200;
    public static final int SABOTAGE_FLEE_TICKS = 80;
    public static final int WHISPER_CHANCE_PER_TICK = 900;
    public static final double GROAN_DISTANCE = 14.0;
    public static final int GROAN_CHANCE_PER_TICK = 220;
    public static final double WHISPER_DISTANCE = 5.0;
    public static final float AMBIENT_VOLUME = 0.8F;
    public static final float ATTACK_SOUND_VOLUME = 1.4F;

    // Урон и перемещение после взрыва
    public static final double EXPLOSION_DAMAGE_HEALTH_FRACTION = 0.50;
    public static final double KNOCKBACK_STRENGTH = 2.4;
    public static final double TELEPORT_MIN_DISTANCE = 2.0;
    public static final double TELEPORT_MAX_DISTANCE = 3.0;

    /** Простая проверка конфигурации, чтобы ошибки баланса ловились при старте. */
    public static void validate() {
        if (MAX_HEALTH <= 0 || MOVEMENT_SPEED <= 0) {
            throw new IllegalStateException("Здоровье и скорость Деда должны быть положительными");
        }
        if (SABOTAGE_MIN_INTERVAL_TICKS > SABOTAGE_MAX_INTERVAL_TICKS) {
            throw new IllegalStateException("Неверный диапазон интервала саботажа");
        }
    }
}
