package client.features.autocombat;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.entity.GameObject;
import client.entity.Item;
import client.entity.Player;
import client.features.autocombat.movement.MovementSystem;
import client.features.autocombat.targeting.TargetingSystem;
import client.network.Session;
import client.network.protocol.Command;
import client.network.protocol.Message;
import client.utils.MathUtils;
import client.world.GameMap;
import client.world.WorldManager;

/**
 * Autonomous loop that runs the AutoCombat feature. Uses a small FSM (IDLE ->
 * TARGETING -> MOVING -> ATTACKING).
 */
public class AutoCombat {

    private static final Logger logger = LoggerFactory.getLogger(AutoCombat.class);

    private final Session session;
    private final CombatConfig config;
    private final TargetingSystem targetingSystem;
    private final MovementSystem movementSystem;
    private final CombatSystem combatSystem;
    private final AutoLootSystem autoLootSystem;
    private final ScheduledExecutorService executor;
    private CombatState state = CombatState.IDLE;

    private long healingDelay = 30_000L;
    private long useMpDelay = 10_000L;
    private long lastUseMpTime = 0;
    private long lastHealingTime = 0;

    public AutoCombat(Session session, CombatConfig config) {
        this.session = session;
        this.config = config;
        this.targetingSystem = new TargetingSystem(session, config);
        this.movementSystem = new MovementSystem(session, config);
        this.combatSystem = new CombatSystem(session, config);
        this.autoLootSystem = new AutoLootSystem(session, config);
        this.executor = Executors.newSingleThreadScheduledExecutor();
        lastHealingTime = System.currentTimeMillis();

    }

    public void start() {
        logger.info("Starting AutoCombat loop...");

        executor.scheduleAtFixedRate(this::update, 0, config.getMovementTickMs(), TimeUnit.MILLISECONDS);

    }

    private void update() {

        try {

            Player player = session.getPlayer();
            if (player == null) {
                logger.debug("Player is null, setting state to IDLE");
                state = CombatState.IDLE;
                return;
            }

            if (player.getId() == -1) {
                logger.debug("Player ID is -1, setting state to IDLE");
                state = CombatState.IDLE;
                return;
            }

            GameMap map = WorldManager.getInstance().getMap();
            if (map != null && map.isInCity()) {
                if (state != CombatState.TELEPORTING) {
                    logger.debug("Transitioning from CITY to TELEPORTING");
                    state = CombatState.TELEPORTING;
                }

            }

            if (!player.isAlive()) {
                state = CombatState.IDLE;
                return;
            }
            if (map != null && !map.isInCity()) {
                handleHealing(player);
                autoLootSystem.processAutoLoot();
            }

            switch (state) {
                case TELEPORTING -> {

                }
                case IDLE -> {
                    state = CombatState.TARGETING;
                }

                case TARGETING -> {
                    GameObject target = targetingSystem.acquireTarget();
                    if (target == null) {

                        state = CombatState.IDLE;
                        break;
                    }
                    logger.info("Acquired target: {}", target.getId());
                    double dist = MathUtils.distance(player.getX(), player.getY(), target.getX(), target.getY());
                    state = (dist > config.getAttackRange()) ? CombatState.MOVING : CombatState.ATTACKING;

                }

                case MOVING -> {
                    GameObject target = targetingSystem.getCurrentTarget();

                    if (target == null) {
                        state = CombatState.TARGETING;
                        break;
                    }

                    boolean reached = movementSystem.moveToTarget(target);

                    if (reached) {
                        state = CombatState.ATTACKING;
                    }
                }

                case ATTACKING -> {
                    GameObject target = targetingSystem.getCurrentTarget();
                    if (target == null) {
                        logger.info("No current target, setting state to TARGETING");
                        state = CombatState.TARGETING;
                        break;
                    }

                    boolean finished = combatSystem.attackTarget(target);
                    if (finished) {

                        state = CombatState.TARGETING;
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Error in bot tick loop", e);
            state = CombatState.IDLE;
        }
    }

    private void handleHealing(Player player) {
        long now = System.currentTimeMillis();

        if (player.shouldUseHpPotion()) {

            Item hpPotion = player.getHpPotion();
            if (hpPotion != null) {
                logger.info("Using HP potion");
                session.send(new Message(Command.USE_POTION).writeShort(hpPotion.getId()));
            }

        }

        long useMpNow = System.currentTimeMillis();
        if ((useMpNow - lastUseMpTime) > useMpDelay) {
            Item mpPotion = player.getMpPotion();
            if (mpPotion != null) {
                logger.info("Using MP potion");
                session.send(new Message(Command.USE_POTION).writeShort(mpPotion.getId()));
            }
            lastUseMpTime = useMpNow;

        }
    }

    public GameObject getTarget() {
        return targetingSystem.getCurrentTarget();
    }

}
