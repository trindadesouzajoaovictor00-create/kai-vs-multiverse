package com.meujogo.fighter;

/** Seis modelos iniciais. O custo indicado é exatamente a quantidade de pixels / 10. */
public final class AmetistaFormPresets {
    private AmetistaFormPresets() {}
    public static AmetistaForm create(String id) {
        if ("lamina".equals(id)) return form("Lâmina",3, shape("lamina",3));
        if ("martelo".equals(id)) return form("Martelo",4, shape("martelo",4));
        if ("escudo".equals(id)) return form("Escudo",2, shape("escudo",2));
        if ("chicote".equals(id)) return form("Chicote",3, shape("chicote",3));
        if ("canhao".equals(id)) return form("Canhão",4, shape("canhao",4));
        if ("pernas-mola".equals(id)) return form("Pernas-mola",3, shape("pernas-mola",3));
        throw new IllegalArgumentException("Forma predefinida desconhecida: "+id);
    }
    public static String[] ids() { return new String[]{"lamina","martelo","escudo","chicote","canhao","pernas-mola"}; }
    private static AmetistaForm form(String name,int pixels,boolean[][] mask) {
        int used=0; for(boolean[] row:mask) for(boolean pixel:row) if(pixel) used++;\n        int remaining=100-used;\n        return new AmetistaForm(name,mask,remaining*4/10,remaining*2/10,remaining*3/10,remaining-(remaining*4/10)-(remaining*2/10)-(remaining*3/10));
    }
    private static boolean[][] shape(String id,int cost) {
        boolean[][] m=new boolean[16][16];
        if("lamina".equals(id)) {
            for(int i=2;i<13;i++) { m[14-i][i]=true; if(i<9)m[15-i][i]=true; }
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
    }ge com.meujogo.fighter;

/** Seis modelos iniciais. O custo indicado é exatamente a quantidade de pixels / 10. */
public final class AmetistaFormPresets {
    private AmetistaFormPresets() {}
    public static AmetistaForm create(String id) {
        if ("lamina".equals(id)) return form("Lâmina",3, shape("lamina",3));
        if ("martelo".equals(id)) return form("Martelo",4, shape("martelo",4));
        if ("escudo".equals(id)) return form("Escudo",2, shape("escudo",2));
        if ("chicote".equals(id)) return form("Chicote",3, shape("chicote",3));
        if ("canhao".equals(id)) return form("Canhão",4, shape("canhao",4));
        if ("pernas-mola".equals(id)) return form("Pernas-mola",3, shape("pernas-mola",3));
        throw new IllegalArgumentException("Forma predefinida desconhecida: "+id);
    }
    public static String[] ids() { return new String[]{"lamina","martelo","escudo","chicote","canhao","pernas-mola"}; }
    private static AmetistaForm form(String name,int pixels,boolean[][] mask) {
        int used=0; for(boolean[] row:mask) for(boolean pixel:row) if(pixel) used++;\n        int remaining=100-used;\n        return new AmetistaForm(name,mask,remaining*4/10,remaining*2/10,remaining*3/10,remaining-(remaining*4/10)-(remaining*2/10)-(remaining*3/10));
    }
    private static boolean[][] shape(int cost) {
        boolean[][] m=new boolean[16][16];
        if(cost==3) { for(int x=2;x<=4;x++)m[7][x]=true; for(int y=5;y<=9;y++)m[y][3]=true; for(int y=5;y<=9;y++)m[y][4]=true; }
        else if(cost==4) { for(int y=5;y<=10;y++)for(int x=4;x<=9;x++)m[y][x]=true; }
        else if(cost==2) { for(int y=5;y<=10;y++)for(int x=5;x<=7;x++)m[y][x]=true; }
        // Ajusta deterministicamente para o número de pixels anunciado.
        int target=cost*10, count=0;
        for(int y=0;y<16;y++)for(int x=0;x<16;x++)if(m[y][x])count++;
        for(int y=0;y<16&&count>target;y++)for(int x=15;x>=0&&count>target;x--)if(m[y][x]){m[y][x]=false;count--;}
        for(int y=0;y<16&&count<target;y++)for(int x=0;x<16&&count<target;x++)if(!m[y][x]){m[y][x]=true;count++;}
        return m;
    }
}
