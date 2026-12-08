package com.meujogo.fighter;

import com.badlogic.gdx.math.Rectangle;

public class Fighter {
    public enum State { IDLE, WALK, JUMP, CROUCH, BLOCK, ATTACK, HIT }
    public enum EffectType {
        NONE, SOLAR_RIFT, PIPE_SWING, DUST_BURST, LIGHT_SLASH, ARCANE_STEP,
        LIGHTNING_COMBO, EMP_PULSE, GRAVITY_PULL, STAR_TENTACLE,
        AMETHYST_BLADE, CRYSTAL_SHARDS, SINGULARITY, CONVERGENCE_WAVE, SHADOW_TIDE
    }
    public static class Attack {
        final int startup, active, recovery, damage, energyCost, hitstun, knockback;
        final int hitCount, hitInterval;
        final float reach, height, yOffset, dashDistance;
        final EffectType effect;
        Attack(int s,int a,int r,int dmg,float reach,float h,float yOff,
               int cost,int stun,int knockback,int hits,int interval,float dash,EffectType effect) {
            startup=s; active=a; recovery=r; damage=dmg; this.reach=reach; height=h; yOffset=yOff;
            energyCost=cost; hitstun=stun; this.knockback=knockback; hitCount=hits;
            hitInterval=interval; dashDistance=dash; this.effect=effect;
        }
        int total(){ return startup+active+recovery; }
    }
    public static class Input {
        public int move;
        public boolean jump,crouch,punch,kick,block,special,alternateSpecial;
        public String adaptedMoveId;
        public AmetistaForm ametistaForm;
        public boolean ametistaTransformed;
    }
    public static final float W=24,H=48,H_CROUCH=30,GROUND=30;
    public static final float SPEED=1.5f,JUMP_FORCE=8f,GRAVITY=.45f;
    private static final String[] SPECIAL_NAMES={"RUPTURA SOLAR","CANO QUEBRADO","CORTE DE LUZ","SEQUENCIA RELAMPAGO","GRAVIDADE ZERO","LAMINA ROXA","JUIZO DO EIXO","MARE SOMBRIA"};
    private static final String[] ALTERNATE_NAMES={"","POEIRA NOS OLHOS","PASSO ARCANO","PULSO EMP","TENTACULO ESTELAR","ESTILHACO","CONVERGENCIA ABSOLUTA",""};
    // Dados ajustados em relacao ao soco de 8 de dano. Golpes multi-hit indicam dano por acerto.
    private static final Attack[] SPECIALS={
        new Attack(10,8,24,22,62,30,8,35,18,6,1,1,0,EffectType.SOLAR_RIFT),
        new Attack(8,5,22,15,48,26,7,32,20,8,1,1,0,EffectType.PIPE_SWING),
        new Attack(9,7,25,13,76,34,10,34,18,7,1,1,0,EffectType.LIGHT_SLASH),
        new Attack(4,9,28,4,42,28,8,34,10,2,3,3,0,EffectType.LIGHTNING_COMBO),
        new Attack(12,9,30,16,92,52,0,38,22,4,1,1,0,EffectType.GRAVITY_PULL),
        new Attack(7,8,24,13,58,38,4,33,20,7,1,1,0,EffectType.AMETHYST_BLADE),
        new Attack(14,10,36,22,110,60,0,42,26,10,1,1,0,EffectType.SINGULARITY),
        new Attack(9,9,30,16,70,48,0,35,20,7,1,1,0,EffectType.SHADOW_TIDE)
    };
    private static final Attack[] ALTERNATE_SPECIALS={
        null,
        new Attack(10,5,26,5,72,32,2,24,13,3,1,1,0,EffectType.DUST_BURST),
        new Attack(4,4,20,9,42,32,4,27,14,4,1,1,30,EffectType.ARCANE_STEP),
        new Attack(10,4,27,6,78,48,0,31,23,3,1,1,0,EffectType.EMP_PULSE),
        new Attack(10,6,25,9,102,20,14,33,19,5,1,1,0,EffectType.STAR_TENTACLE),
        new Attack(11,9,29,4,70,28,7,34,12,3,3,3,0,EffectType.CRYSTAL_SHARDS),
        new Attack(10,12,34,5,96,56,0,40,14,4,4,3,0,EffectType.CONVERGENCE_WAVE),
        null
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
    private String currentMoveName, currentMoveId, startedAdaptedMoveId;
    private int hitsLanded, lastHitFrame=-1, hitEffectFrames;
    private EffectType lastHitEffect=EffectType.NONE;
    private AmetistaForm activeAmetistaForm;
    private boolean ametistaTransformed;

    public Fighter(float x,int facing){ this(x,facing,0); }
    public Fighter(float x,int facing,int characterId){
        this.x=x; this.y=GROUND; this.facing=facing; this.characterId=Math.max(0,Math.min(7,characterId));
    }
    public void update(Input in,float opponentX){
        boolean onGround=y<=GROUND && vy<=0;
        activeAmetistaForm=in.ametistaForm;
        ametistaTransformed=in.ametistaTransformed && activeAmetistaForm!=null;
        if(specialCooldown>0) specialCooldown--;
        if(hitEffectFrames>0) hitEffectFrames--;
        energy=Math.min(100f,energy+.035f);
        if(hitstun>0){ hitstun--; state=State.HIT; if(hitstun==0) state=State.IDLE; }
        else if(state==State.ATTACK){
            attackFrame++;
            if(attackFrame>=current.total()){ state=State.IDLE; specialAttack=false; currentMoveName=null; currentMoveId=null; }
        } else {
            facing=opponentX>=x?1:-1;
            Attack adaptedAttack = in.adaptedMoveId == null ? null : getAdaptedAttack(in.adaptedMoveId);
            if(onGround && adaptedAttack != null && energy>=adaptedAttack.energyCost && specialCooldown==0){
                startSpecial(adaptedAttack,in.adaptedMoveId,getAdaptedMoveName(in.adaptedMoveId));
                startedAdaptedMoveId=in.adaptedMoveId;
            } else if(onGround && in.special && specialCooldown==0){
                boolean alternate=in.alternateSpecial && ALTERNATE_SPECIALS[characterId]!=null;
                Attack chosen=alternate?ALTERNATE_SPECIALS[characterId]:SPECIALS[characterId];
                if(energy>=chosen.energyCost) {
                    String moveId=getSpecialMoveId(characterId,alternate);
                    String moveName=alternate?ALTERNATE_NAMES[characterId]:SPECIAL_NAMES[characterId];
                    startSpecial(chosen,moveId,moveName);
                }
            } else if(onGround && (in.punch||in.kick)){
                if(ametistaTransformed) {
                    int[] bounds=activeAmetistaForm.getBounds();
                    int extraDamage=activeAmetistaForm.getDamageTenths()/10;
                    int extraSpeed=activeAmetistaForm.getSpeedTenths()/10;
                    int extraRange=activeAmetistaForm.getRangeTenths()/10;
                    int extraEffect=activeAmetistaForm.getEffectTenths()/5;
                    int baseDamage=in.kick?14:8, baseRecovery=in.kick?14:10;
                    float shapeReach=Math.max(12,bounds[2]*2f+extraRange);
                    float shapeHeight=Math.max(8,bounds[3]*2f);
                    float shapeY=bounds[1]*2f;
                    current=new Attack(in.kick?8:5,in.kick?5:4,Math.max(6,baseRecovery+activeAmetistaForm.getPixelCount()/10-extraSpeed),
                        baseDamage+extraDamage+activeAmetistaForm.getPixelCount()/10,shapeReach,shapeHeight,shapeY,0,18+extraEffect,6,1,1,0,EffectType.NONE);
                } else {
                    current=in.kick?new Attack(8,5,14,14,16,12,8,0,18,6,1,1,0,EffectType.NONE):new Attack(5,4,10,8,14,12,18,0,18,6,1,1,0,EffectType.NONE);
                }
                specialAttack=false; currentMoveName=null; currentMoveId=null;
                state=State.ATTACK; attackFrame=0; hitConnected=false; hitsLanded=0; lastHitFrame=-1;
            } else if(onGround&&in.block) state=State.BLOCK;
            else if(onGround&&in.crouch) state=State.CROUCH;
            else {
                x+=in.move*SPEED*(ametistaTransformed?1f+activeAmetistaForm.getSpeedTenths()/100f:1f);
                if(in.jump&&onGround) vy=JUMP_FORCE;
                if(!onGround) state=State.JUMP;
                else state=in.move!=0?State.WALK:State.IDLE;
            }
        }
        if(y>GROUND||vy>0){ vy-=GRAVITY; y+=vy; if(y<=GROUND){y=GROUND;vy=0;} }
        x=Math.max(0,Math.min(Main.WORLD_W-W,x));
    }
    private void startSpecial(Attack attack,String moveId,String moveName) {
        current=attack; energy-=attack.energyCost; specialCooldown=50;
        specialAttack=true; currentMoveName=moveName; currentMoveId=moveId;
        state=State.ATTACK; attackFrame=0; hitConnected=false; hitsLanded=0; lastHitFrame=-1;
        if(attack.dashDistance>0) x=Math.max(0,Math.min(Main.WORLD_W-W,x+facing*attack.dashDistance));
    }
    public float getHeight(){return state==State.CROUCH?H_CROUCH:H;}
    public Rectangle getHurtbox(){return new Rectangle(x,y,W,getHeight());}
    public Rectangle getHitbox(){
        if(!canConnectHit()) return null;
        float reach=current.reach;
        float hx=facing==1?x+W:x-reach;
        if(ametistaTransformed && !specialAttack && current.damage>=8) {
            int[] bounds=activeAmetistaForm.getBounds();
            reach=Math.max(12,bounds[2]*2f+activeAmetistaForm.getRangeTenths()/10f);
            float height=Math.max(8,bounds[3]*2f);
            return new Rectangle(hx,y+bounds[1]*2f,reach,height);
        }
        return new Rectangle(hx,y+current.yOffset,reach,current.height);
    }
    public boolean canConnectHit() {
        if(state!=State.ATTACK || current==null || attackFrame<current.startup ||
           attackFrame>=current.startup+current.active || hitsLanded>=current.hitCount) return false;
        int pulse=current.hitInterval<=1?0:(attackFrame-current.startup)%current.hitInterval;
        return pulse==0 && attackFrame!=lastHitFrame;
    }
    public void registerHit() {
        if(current==null || !canConnectHit()) return;
        hitsLanded++; lastHitFrame=attackFrame;
        hitConnected=hitsLanded>=current.hitCount;
    }
    public boolean isKick(){return !specialAttack&&current!=null&&current.damage==14;}
    public boolean isSpecial(){return specialAttack&&state==State.ATTACK;}
    public String getSpecialName(){return currentMoveName == null ? SPECIAL_NAMES[characterId] : currentMoveName;}
    public String getCurrentMoveId(){return isSpecial()?currentMoveId:null;}
    public float getEnergy(){return energy;}
    public int getAttackPhase(){
        if(current==null)return 0;
        if(attackFrame<current.startup)return 0;
        if(attackFrame<current.startup+current.active)return 1;
        return 2;
    }
    public int getAttackFrame(){return attackFrame;}
    public int getAttackTotalFrames(){return current==null?1:current.total();}
    public int getDamage(){return current==null?0:current.damage;}
    public int getCurrentHitstun(){return current==null?18:current.hitstun;}
    public int getCurrentKnockback(){return current==null?6:current.knockback;}
    public int getImpactDirection(){return current!=null&&current.effect==EffectType.GRAVITY_PULL?-facing:facing;}
    public EffectType getCurrentEffect(){return current==null?EffectType.NONE:current.effect;}
    public EffectType getLastHitEffect(){return lastHitEffect;}
    public int getHitEffectFrames(){return hitEffectFrames;}
    public String getCopyableMoveId() {
        return isSpecial() && characterId >= 1 && characterId <= 5 ? currentMoveId : null;
    }
    public static String getSpecialMoveId(int character,boolean alternate) {
        if(character<0 || character>=SPECIAL_NAMES.length) return null;
        if(alternate && ALTERNATE_SPECIALS[character]==null) return null;
        if(character>=1 && character<=5) return "rival:"+character+(alternate?":alt":"");
        if(character==6) return "boss:zenith"+(alternate?":alt":"");
        if(character==0) return alternate?null:"kai:solar";
        return alternate?null:"shadow:mare";
    }
    public static String getAlternateSpecialName(int character) {
        return character>=0 && character<ALTERNATE_NAMES.length && ALTERNATE_SPECIALS[character]!=null
            ? ALTERNATE_NAMES[character] : "INDISPONIVEL";
    }
    public boolean shouldUseAlternateSpecial(float distance,State opponentState) {
        Attack alternate=ALTERNATE_SPECIALS[characterId];
        if(alternate==null) return false;
        boolean insideAlternateRange=distance<=alternate.reach+W+alternate.dashDistance;
        switch(characterId) {
            case 1: return distance>50f && insideAlternateRange;
            case 2: return distance>46f && insideAlternateRange;
            case 3: return distance>44f && insideAlternateRange;
            case 4: return distance>66f && insideAlternateRange;
            case 5: return distance>50f && insideAlternateRange;
            case 6: return insideAlternateRange && (distance>64f || opponentState==State.BLOCK);
            default: return false;
        }
    }
    public float getSpecialMaxReach(boolean alternate) {
        Attack attack=alternate && ALTERNATE_SPECIALS[characterId]!=null
            ? ALTERNATE_SPECIALS[characterId] : SPECIALS[characterId];
        return attack.reach+W+attack.dashDistance;
    }
    public static boolean isAdaptableMoveId(String moveId) {
        if(moveId==null) return false;
        String[] parts=moveId.split(":");
        if(parts.length<2 || parts.length>3 || !"rival".equals(parts[0])) return false;
        try {
            int rival=Integer.parseInt(parts[1]);
            return rival>=1 && rival<=5 && (parts.length==2 || "alt".equals(parts[2]));
        } catch(NumberFormatException ignored) { return false; }
    }
    public static String getAdaptedMoveName(String moveId) {
        if(!isAdaptableMoveId(moveId)) return null;
        String[] parts=moveId.split(":");
        int rival=Integer.parseInt(parts[1]);
        return parts.length==3?ALTERNATE_NAMES[rival]:SPECIAL_NAMES[rival];
    }
    private static Attack getAdaptedAttack(String moveId) {
        if(!isAdaptableMoveId(moveId)) return null;
        String[] parts=moveId.split(":");
        int rival=Integer.parseInt(parts[1]);
        return parts.length==3?ALTERNATE_SPECIALS[rival]:SPECIALS[rival];
    }
    public String consumeStartedAdaptedMoveId() {
        String result=startedAdaptedMoveId; startedAdaptedMoveId=null; return result;
    }
    public void takeHit(int damage,int knockbackDir){
        takeHit(damage,knockbackDir,18,6,EffectType.NONE);
    }
    public void takeHit(int damage,int knockbackDir,int stun,int knockback,EffectType effect){
        lastHitEffect=effect==null?EffectType.NONE:effect;
        hitEffectFrames=8;
        if(state==State.BLOCK){
            health=Math.max(0,health-Math.max(1,damage/5));
            x+=knockbackDir*3; energy=Math.min(100,energy+2); return;
        }
        health=Math.max(0,health-damage);
        hitstun=Math.max(1,stun); state=State.HIT; x+=knockbackDir*knockback;
        energy=Math.min(100,energy+8);
    }
    public boolean isAlive(){return health>0;}
}
