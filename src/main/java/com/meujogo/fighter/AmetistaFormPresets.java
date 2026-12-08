package com.meujogo.fighter;

/** Seis modelos iniciais. O custo indicado é exatamente a quantidade de pixels / 10. */
public final class AmetistaFormPresets {
    private AmetistaFormPresets() {}
    public static AmetistaForm create(String id) {
        if ("lamina".equals(id)) return form("Lâmina",3, shape(3));
        if ("martelo".equals(id)) return form("Martelo",4, shape(4));
        if ("escudo".equals(id)) return form("Escudo",2, shape(2));
        if ("chicote".equals(id)) return form("Chicote",3, shape(3));
        if ("canhao".equals(id)) return form("Canhão",4, shape(4));
        if ("pernas-mola".equals(id)) return form("Pernas-mola",3, shape(3));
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
