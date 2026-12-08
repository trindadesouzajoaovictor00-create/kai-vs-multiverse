package com.meujogo.fighter;

/** Seis modelos iniciais com contagem exata de pixels. */
public final class AmetistaFormPresets {
    private AmetistaFormPresets() {}
    public static AmetistaForm create(String id) {
        int cost;
        String name;
        if ("lamina".equals(id)) { name="Lamina"; cost=3; }
        else if ("martelo".equals(id)) { name="Martelo"; cost=4; }
        else if ("escudo".equals(id)) { name="Escudo"; cost=2; }
        else if ("chicote".equals(id)) { name="Chicote"; cost=3; }
        else if ("canhao".equals(id)) { name="Canhao"; cost=4; }
        else if ("pernas-mola".equals(id)) { name="Pernas-mola"; cost=3; }
        else throw new IllegalArgumentException("Forma predefinida desconhecida: "+id);
        boolean[][] mask=shape(id,cost);
        int remaining=100-cost*10;
        int damage=remaining*4/10, speed=remaining*2/10, range=remaining*3/10;
        int effect=remaining-damage-speed-range;
        return new AmetistaForm(name,mask,damage,speed,range,effect);
    }
    public static String[] ids() { return new String[]{"lamina","martelo","escudo","chicote","canhao","pernas-mola"}; }
    private static boolean[][] shape(String id,int cost) {
        boolean[][] m=new boolean[16][16];
        if("lamina".equals(id)) {
            for(int i=2;i<13;i++){m[14-i][i]=true;if(i<9)m[15-i][i]=true;}
            for(int y=10;y<14;y++)m[y][3]=true;
        } else if("martelo".equals(id)) {
            for(int y=3;y<8;y++)for(int x=5;x<12;x++)m[y][x]=true;
            for(int y=8;y<13;y++)m[y][8]=true;
        } else if("escudo".equals(id)) {
            for(int y=3;y<12;y++)for(int x=4;x<12;x++)if(x>=7-(y-3)/2&&x<=8+(y-3)/2)m[y][x]=true;
        } else if("chicote".equals(id)) {
            for(int x=1;x<13;x++)m[8+(x%4==0?1:x%4==2?-1:0)][x]=true;
            for(int x=4;x<8;x++)m[7][x]=true;
        } else if("canhao".equals(id)) {
            for(int y=6;y<10;y++)for(int x=3;x<12;x++)m[y][x]=true;
            for(int y=5;y<11;y++)m[y][3]=true;
        } else {
            for(int x=4;x<7;x++)for(int y=4;y<13;y++)if(y%2==0)m[y][x]=true;
            for(int x=10;x<13;x++)for(int y=4;y<13;y++)if(y%2==0)m[y][x]=true;
        }
        int target=cost*10,count=0;
        for(int y=0;y<16;y++)for(int x=0;x<16;x++)if(m[y][x])count++;
        for(int y=15;y>=0&&count>target;y--)for(int x=15;x>=0&&count>target;x--)if(m[y][x]){m[y][x]=false;count--;}
        for(int y=0;y<16&&count<target;y++)for(int x=0;x<16&&count<target;x++)if(!m[y][x]){m[y][x]=true;count++;}
        return m;
    }
}
