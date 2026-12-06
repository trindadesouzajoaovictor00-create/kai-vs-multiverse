package com.meujogo.fighter;

import com.badlogic.gdx.math.Rectangle;

public class Fighter {
    public enum State { IDLE, WALK, JUMP, CROUCH, BLOCK, ATTACK, HIT }

    /** Dados de um golpe (frames de 1/60s). */
    public static class Attack {
        final int startup, active, recovery, damage;
        final float reach, height, yOffset;
        Attack(int s, int a, int r, int dmg, float reach, float h, float yOff) {
            startup = s; active = a; recovery = r; damage = dmg;
            this.reach = reach; this.height = h; this.yOffset = yOff;
        }
        int total() { return startup + active + recovery; }
    }

    public static final Attack PUNCH = new Attack(5, 4, 10, 8, 14, 12, 18);
    public static final Attack KICK  = new Attack(8, 5, 14, 14, 16, 12, 8);

    /** Entradas de um frame. */
    public static class Input {
        public int move;
        public boolean jump, crouch, punch, kick, block;
    }

    public static final float W = 24, H = 48, H_CROUCH = 30, GROUND = 30;
    public static final float SPEED = 1.5f, JUMP_FORCE = 8f, GRAVITY = 0.45f;

    public float x, y, vy;
    public int facing = 1;
    public int health = 100;
    public State state = State.IDLE;
    public boolean hitConnected;

    private Attack current;
    private int attackFrame, hitstun;

    public Fighter(float x, int facing) {
        this.x = x;
        this.y = GROUND;
        this.facing = facing;
    }

    public void update(Input in, float opponentX) {
        boolean onGround = y <= GROUND && vy <= 0;

        if (hitstun > 0) {
            hitstun--;
            state = State.HIT;
            if (hitstun == 0) state = State.IDLE;
        } else if (state == State.ATTACK) {
            attackFrame++;
            if (attackFrame >= current.total()) state = State.IDLE;
        } else {
            facing = opponentX >= x ? 1 : -1;

            if (onGround && (in.punch || in.kick)) {
                current = in.kick ? KICK : PUNCH;
                state = State.ATTACK;
                attackFrame = 0;
                hitConnected = false;
            } else if (onGround && in.block) {
                state = State.BLOCK;
            } else if (onGround && in.crouch) {
                state = State.CROUCH;
            } else {
                x += in.move * SPEED;
                if (in.jump && onGround) vy = JUMP_FORCE;
                if (!onGround) state = State.JUMP;
                else state = (in.move != 0) ? State.WALK : State.IDLE;
            }
        }

        if (y > GROUND || vy > 0) {
            vy -= GRAVITY;
            y += vy;
            if (y <= GROUND) { y = GROUND; vy = 0; }
        }

        x = Math.max(0, Math.min(Main.WORLD_W - W, x));
    }

    public float getHeight() {
        return state == State.CROUCH ? H_CROUCH : H;
    }

    public Rectangle getHurtbox() {
        return new Rectangle(x, y, W, getHeight());
    }

    public Rectangle getHitbox() {
        if (state != State.ATTACK) return null;
        if (attackFrame < current.startup || attackFrame >= current.startup + current.active) return null;
        float hx = facing == 1 ? x + W : x - current.reach;
        return new Rectangle(hx, y + current.yOffset, current.reach, current.height);
    }

    public boolean isKick() {
        return current == KICK;
    }

    /** 0 = startup, 1 = ativo, 2 = recovery. */
    public int getAttackPhase() {
        if (current == null) return 0;
        if (attackFrame < current.startup) return 0;
        if (attackFrame < current.startup + current.active) return 1;
        return 2;
    }

    public int getDamage() {
        return current == null ? 0 : current.damage;
    }

    public void takeHit(int damage, int knockbackDir) {
        if (state == State.BLOCK) {
            health = Math.max(0, health - Math.max(1, damage / 5));
            x += knockbackDir * 3;
            return;
        }
        health = Math.max(0, health - damage);
        hitstun = 18;
        state = State.HIT;
        x += knockbackDir * 6;
    }

    public boolean isAlive() {
        return health > 0;
    }
}