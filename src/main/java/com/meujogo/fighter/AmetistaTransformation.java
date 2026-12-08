package com.meujogo.fighter;

/** Energia, seleção e vulnerabilidade da transformação. Tempo em frames a 60 FPS. */
public final class AmetistaTransformation {
    public static final int TRANSFORM_FRAMES=12, COOLDOWN_FRAMES=60;
    private float energy;
    private int transitionFrames,cooldownFrames,activeSlot=-1;
    private boolean transformed;
    public void update() {
        if(cooldownFrames>0)cooldownFrames--;
        if(transitionFrames>0&&--transitionFrames==0)transformed=activeSlot>=0;
        if(transformed) {
            energy=Math.max(0,energy-.25f);
            if(energy<=0){transformed=false;activeSlot=-1;}
        }
    }
    public boolean request(int slot) {
        if(slot<0||slot>2||cooldownFrames>0||transitionFrames>0||energy<20)return false;
        if(transformed&&activeSlot==slot){transformed=false;activeSlot=-1;cooldownFrames=COOLDOWN_FRAMES;return true;}
        activeSlot=slot;transformed=false;transitionFrames=TRANSFORM_FRAMES;cooldownFrames=COOLDOWN_FRAMES;
        return true;
    }
    public void addEnergy(float damage){if(damage>0)energy=Math.min(100,energy+damage*.65f);}
    public float getEnergy(){return energy;}
    public boolean isTransformed(){return transformed;}
    public boolean isTransitioning(){return transitionFrames>0;}
    public int getActiveSlot(){return transformed?activeSlot:-1;}
    public int getTransitionFrames(){return transitionFrames;}
    public int getCooldownFrames(){return cooldownFrames;}
}
