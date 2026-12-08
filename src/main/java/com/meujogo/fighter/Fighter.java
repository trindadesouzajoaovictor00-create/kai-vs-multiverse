package com.meujogo.fighter;

import com.badlogic.gdx.math.Rectangle;

public class Fighter {
    public enum State { IDLE, WALK, JUMP, CROUCH, BLOCK, ATTACK, HIT }
    public static class Attack {
        final int startup, active, recovery, damage;
        final float reach, height, yOffset;
        Attack(int s,int a,int r,int dmg,float reach,float h,float yOff) {
            startup=s; active=a; recovery=r; damage=dmg; this.reach=reach; this.height=h; yOffset=yOff;
        }
        int total(){ return startup+active+recovery; }
    }
    public static class Input {
        public int move;
        public boolean jump,crouch,punch,kick,block,special;
        public String adaptedMoveId;
    }
    public static final float W=24,H=48,H_CROUCH=30,GROUND=30;
    public static final float SPEED=1.5f,JUMP_FORCE=8f,GRAVITY=.45f;
    private static final int SPECIAL_COST=35;
    private static final String[] SPECIAL_NAMES={"RUPTURA SOLAR","CANO QUEBRADO","CORTE DE LUZ","SEQUENCIA RELAMPAGO","GRAVIDADE ZERO","LAMINA ROXA","JUÍZO DO EIXO","MARÉ SOMBRIA"};
    private static final String[] ADAPTED_NAMES={"","CANO QUEBRADO","CORTE DE LUZ","SEQUENCIA RELAMPAGO","GRAVIDADE ZERO","LAMINA ROXA"};
    private static final Attack[] SPECIALS={
        new Attack(10,8,24,22,62,30,8),
        new Attack(8,5,22,25,48,26,7),
        new Attack(9,7,25,23,76,34,10),
        new Attack(4,12,28,5,42,28,8),
        new Attack(12,9,30,27,92,52,0),
        new Attack(7,8,24,21,58,38,4),
        new Attack(14,10,36,32,110,60,0),
        new Attack(9,9,30,26,70,48,0)
    };

    public float x,y,vy;
    public int facing=1,health=100;
    public State state=State.IDLE;
    public boolean hitConnected;
    private Attack current;
    private int attackFrame,hitstun,characterId;
    private float energy=50f;
    private boolean specialAttack;
    private int specialCooldown;
    private String currentMoveName, startedAdaptedMoveId;

    public Fighter(float x,int facing){ this(x,facing,0); }
    public Fighter(float x,int facing,int characterId){
        this.x=x; this.y=GROUND; this.facing=facing; this.characterId=Math.max(0,Math.min(7,characterId));
    }
    public void update(Input in,float opponentX){
        boolean onGround=y<=GROUND && vy<=0;
        if(specialCooldown>0) specialCooldown--;
        energy=Math.min(100f,energy+.035f);
        if(hitstun>0){ hitstun--; state=State.HIT; if(hitstun==0) state=State.IDLE; }
        else if(state==State.ATTACK){
            attackFrame++;
            if(attackFrame>=current.total()){ state=State.IDLE; specialAttack=false; currentMoveName=null; }
        } else {
            facing=opponentX>=x?1:-1;
            Attack adaptedAttack = in.adaptedMoveId == null ? null : getAdaptedAttack(in.adaptedMoveId);
            if(onGround && adaptedAttack != null && energy>=SPECIAL_COST && specialCooldown==0){
                current=adaptedAttack; energy-=SPECIAL_COST; specialCooldown=50;
                specialAttack=true; currentMoveName=getAdaptedMoveName(in.adaptedMoveId);
                startedAdaptedMoveId=in.adaptedMoveId;
                state=State.ATTACK; attackFrame=0; hitConnected=false;
            } else if(onGround && in.special && energy>=SPECIAL_COST && specialCooldown==0){
                current=SPECIALS[characterId]; energy-=SPECIAL_COST; specialCooldown=50;
                specialAttack=true; currentMoveName=SPECIAL_NAMES[characterId];
                state=State.ATTACK; attackFrame=0; hitConnected=false;
            } else if(onGround && (in.punch||in.kick)){
                current=in.kick?new Attack(8,5,14,14,16,12,8):new Attack(5,4,10,8,14,12,18);
                specialAttack=false; currentMoveName=null; state=State.ATTACK; attackFrame=0; hitConnected=false;
            } else if(onGround&&in.block) state=State.BLOCK;
            else if(onGround&&in.crouch) state=State.CROUCH;
            else {
                x+=in.move*SPEED;
                if(in.jump&&onGround) vy=JUMP_FORCE;
                if(!onGround) state=State.JUMP;
                else state=in.move!=0?State.WALK:State.IDLE;
            }
        }
        if(y>GROUND||vy>0){ vy-=GRAVITY; y+=vy; if(y<=GROUND){y=GROUND;vy=0;} }
        x=Math.max(0,Math.min(Main.WORLD_W-W,x));
    }
    public float getHeight(){return state==State.CROUCH?H_CROUCH:H;}
    public Rectangle getHurtbox(){return new Rectangle(x,y,W,getHeight());}
    public Rectangle getHitbox(){
        if(state!=State.ATTACK||current==null||attackFrame<current.startup||attackFrame>=current.startup+current.active)return null;
        float reach=current.reach;
        float hx=facing==1?x+W:x-reach;
        return new Rectangle(hx,y+current.yOffset,reach,current.height);
    }
    public boolean isKick(){return !specialAttack&&current!=null&&current.damage==14;}
    public boolean isSpecial(){return specialAttack&&state==State.ATTACK;}
    public String getSpecialName(){return currentMoveName == null ? SPECIAL_NAMES[characterId] : currentMoveName;}
    public float getEnergy(){return energy;}
    public int getAttackPhase(){
        if(current==null)return 0;
        if(attackFrame<current.startup)return 0;
        if(attackFrame<current.startup+current.active)return 1;
        return 2;
    }
    public int getDamage(){return current==null?0:current.damage;}
    public String getCopyableMoveId() {
        return isSpecial() && characterId >= 1 && characterId <= 5 ? "rival:" + characterId : null;
    }
    public static boolean isAdaptableMoveId(String moveId) {
        if (moveId == null || !moveId.startsWith("rival:")) return false;
        try { int rival = Integer.parseInt(moveId.substring(6)); return rival >= 1 && rival <= 5; }
        catch (NumberFormatException ignored) { return false; }
    }
    public static String getAdaptedMoveName(String moveId) {
        if (!isAdaptableMoveId(moveId)) return null;
        return ADAPTED_NAMES[Integer.parseInt(moveId.substring(6))];
    }
    private static Attack getAdaptedAttack(String moveId) {
        if (!isAdaptableMoveId(moveId)) return null;
        return SPECIALS[Integer.parseInt(moveId.substring(6))];
    }
    public String consumeStartedAdaptedMoveId() {
        String result=startedAdaptedMoveId; startedAdaptedMoveId=null; return result;
    }
    public void takeHit(int damage,int knockbackDir){
        if(state==State.BLOCK){health=Math.max(0,health-Math.max(1,damage/5));x+=knockbackDir*3;energy=Math.min(100,energy+2);return;}
        health=Math.max(0,health-damage);hitstun=18;state=State.HIT;x+=knockbackDir*6;energy=Math.min(100,energy+8);
    }
    public boolean isAlive(){return health>0;}
}
