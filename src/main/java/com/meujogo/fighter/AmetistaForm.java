package com.meujogo.fighter;

import java.util.Arrays;

/** Modelo de uma forma de Ametista: mascara 16x16 e orçamento em décimos. */
public final class AmetistaForm {
    public static final int SIZE = 16;
    public static final int TOTAL_TENTHS = 100;
    private final String name;
    private final boolean[][] pixels;
    private int damageTenths, speedTenths, rangeTenths, effectTenths;

    public AmetistaForm(String name, boolean[][] pixels, int damage, int speed, int range, int effect) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Nome da forma vazio");
        if (pixels == null || pixels.length != SIZE) throw new IllegalArgumentException("A grade deve ter 16 linhas");
        this.name = name;
        this.pixels = new boolean[SIZE][SIZE];
        for (int y=0;y<SIZE;y++) {
            if (pixels[y] == null || pixels[y].length != SIZE) throw new IllegalArgumentException("A grade deve ser 16x16");
            this.pixels[y] = Arrays.copyOf(pixels[y], SIZE);
        }
        setAttributes(damage, speed, range, effect);
        validate();
    }

    public String getName() { return name; }
    public boolean isPainted(int x,int y) { return x>=0&&x<SIZE&&y>=0&&y<SIZE&&pixels[y][x]; }
    public boolean[][] copyPixels() {
        boolean[][] copy=new boolean[SIZE][SIZE];
        for(int y=0;y<SIZE;y++) copy[y]=Arrays.copyOf(pixels[y],SIZE);
        return copy;
    }
    public int getPixelCount() { int n=0; for(boolean[] row:pixels) for(boolean p:row) if(p)n++; return n; }
    public int getDamageTenths(){return damageTenths;}
    public int getSpeedTenths(){return speedTenths;}
    public int getRangeTenths(){return rangeTenths;}
    public int getEffectTenths(){return effectTenths;}
    public int getUsedTenths(){return getPixelCount()+damageTenths+speedTenths+rangeTenths+effectTenths;}
    public int getRemainingTenths(){return TOTAL_TENTHS-getUsedTenths();}
    public void setAttributes(int damage,int speed,int range,int effect) {
        if(damage<0||speed<0||range<0||effect<0) throw new IllegalArgumentException("Atributos não podem ser negativos");
        damageTenths=damage; speedTenths=speed; rangeTenths=range; effectTenths=effect;
        validate();
    }
    public void paint(int x,int y,boolean value) {
        if(x<0||x>=SIZE||y<0||y>=SIZE) return;
        if(pixels[y][x]==value)return;
        pixels[y][x]=value;
        if(getUsedTenths()>TOTAL_TENTHS) { pixels[y][x]=!value; throw new IllegalStateException("Orçamento de 10 pontos excedido"); }
    }
    public int[] getBounds() {
        int minX=SIZE,minY=SIZE,maxX=-1,maxY=-1;
        for(int y=0;y<SIZE;y++)for(int x=0;x<SIZE;x++)if(pixels[y][x]){
            minX=Math.min(minX,x);minY=Math.min(minY,y);maxX=Math.max(maxX,x);maxY=Math.max(maxY,y);
        }
        return maxX<0?new int[]{0,0,0,0}:new int[]{minX,minY,maxX-minX+1,maxY-minY+1};
    }
    public void validate() {
        if(getPixelCount()>TOTAL_TENTHS || getUsedTenths()>TOTAL_TENTHS)
            throw new IllegalArgumentException("Forma ultrapassa 10 pontos");
    }
}
