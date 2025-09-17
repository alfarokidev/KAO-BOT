package client.features.autocombat;

import client.entity.GameObject;
import client.entity.Player;
import client.network.Session;
import client.network.protocol.Command;
import client.network.protocol.Message;

public class CombatExecutor {

    private final Session session;

    private static final byte BASIC_ATTACK_ID = 0;
    private int comboIndex = -1;
    private final int[] comboSequence = {2, 4, 6};

    private long lastGlobalAttackTime = 0;
    private static final long GLOBAL_DELAY = 500; // 1 second delay for skills

    public CombatExecutor(Session session) {
        this.session = session;
    }

    public void sendAttack(GameObject target) {
        if (session == null || target == null) {
            return;
        }

        Player player = session.getPlayer();
        if (player == null) {
            return;
        }

        int skillId = selectNextAvailableSkill();

        if (skillId == BASIC_ATTACK_ID) {
            sendBasicAttack(target);
            return;
        }

        // Skills require global delay
        long now = System.currentTimeMillis();
        if (now - lastGlobalAttackTime < GLOBAL_DELAY) {
            // too soon, fallback to basic attack instead of skipping
            sendBasicAttack(target);
            return;
        }

        if (target.getLevel() < player.getLevel()) {
            sendBasicAttack(target);
            return;
        }

        // Send skill
        sendAttack(target, skillId);
        lastGlobalAttackTime = now;
        CooldownManager.getInstance().setSkillCooldown(skillId, BotConfig.getSkillCooldown(skillId)); // e.g. 1.5s
        // per-skill
        // cooldown
    }

    /**
     * Rotate through combo skills and pick the first that's ready
     */
    private int selectNextAvailableSkill() {
        if (comboSequence == null || comboSequence.length == 0) {
            return BASIC_ATTACK_ID;
        }

        for (int i = 0; i < comboSequence.length; i++) {
            comboIndex = (comboIndex + 1) % comboSequence.length;
            int skillId = comboSequence[comboIndex];

            if (CooldownManager.getInstance().isSkillReady(skillId)) {
                return skillId;
            }
        }
        // if none available → basic attack
        return BASIC_ATTACK_ID;
    }

    public void sendBasicAttack(GameObject target) {
        Message m = new Message(Command.FIRE_MONSTER);
        m.writeByte(BASIC_ATTACK_ID)
                .writeByte(1)
                .writeShort(target.getId());
        session.send(m);

    }

    private void sendAttack(GameObject target, int skillId) {
        Message m = new Message(Command.FIRE_MONSTER);
        m.writeByte(skillId)
                .writeByte(1)
                .writeShort(target.getId());
        session.send(m);

    }
}
