package com.meujogo.fighter;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/** Arenas em camadas, com silhuetas, estruturas e elementos ambientais animados. */
public class SceneRenderer {
    public void draw(ShapeRenderer s,int rival,float t){
        switch(rival){
            case 1: ashes(s,t);break;
            case 2: aeloria(s,t);break;
            case 3: neon(s,t);break;
            case 4: voidRealm(s,t);break;
            case 5: amethyst(s,t);break;
            case 6: axis(s,t);break;
            default: shadows(s,t);break;
        }
    }
    private void bg(ShapeRenderer s,float r,float g,float b){s.setColor(r,g,b,1);s.rect(0,0,384,216);}
    private void ground(ShapeRenderer s,float r,float g,float b){
        s.setColor(r,g,b,1);s.rect(0,0,384,31);
        s.setColor(r*.55f,g*.55f,b*.55f,1);s.rect(0,29,384,2);
        for(int x=0;x<384;x+=32){s.rect(x,8,18,1);s.rect(x+12,17,10,1);}
    }
    private void stars(ShapeRenderer s,float t,float r,float g,float b){
        s.setColor(r,g,b,1);for(int i=0;i<42;i++){float x=(i*97+13)%384;float y=42+(i*53)%165+(float)Math.sin(t*1.5+i)*2;s.rect(x,y,1.5f,1.5f);}
    }
    private void ashes(ShapeRenderer s,float t){
        bg(s,.13f,.075f,.075f);s.setColor(.52f,.20f,.12f,1);s.circle(300,164,24);
        s.setColor(.19f,.13f,.13f,1);
        for(int i=0;i<8;i++){float x=i*58-18;s.triangle(x,30,x+28,125+(i%3)*17,x+65,30);}
        s.setColor(.08f,.075f,.08f,1);
        for(int x=8;x<384;x+=48){s.rect(x,30,12,42+(x%5)*13);s.triangle(x-7,72+(x%5)*13,x+6,108+(x%5)*13,x+19,72+(x%5)*13);}
        for(int i=0;i<15;i++){s.setColor(.55f,.27f,.17f,.75f);s.circle((i*71+(t*13)%384)%384,38+(i*29)%95,1.5f);}
        ground(s,.19f,.12f,.11f);
    }
    private void aeloria(ShapeRenderer s,float t){
        bg(s,.18f,.34f,.40f);s.setColor(.92f,.79f,.52f,1);s.circle(302,166,21);
        s.setColor(.12f,.22f,.23f,1);
        for(int x=5;x<384;x+=44){s.rect(x+13,30,7,73);s.circle(x+16,108,22);s.rect(x+2,30,30,5);}
        s.setColor(.47f,.46f,.43f,1);s.rect(236,30,110,66);s.triangle(225,96,291,151,357,96);
        s.setColor(.20f,.16f,.25f,1);s.rect(278,30,26,42);
        s.setColor(.75f,.68f,.45f,1);for(int x=24;x<370;x+=82)s.circle(x,65+(float)Math.sin(t+x)*2,2);
        ground(s,.13f,.25f,.18f);
    }
    private void neon(ShapeRenderer s,float t){
        bg(s,.018f,.025f,.10f);stars(s,t,.15f,.38f,.72f);
        for(int x=-4;x<384;x+=31){float h=75+(x*7%53);s.setColor(.075f,.06f,.20f,1);s.rect(x,30,25,h);s.setColor(.06f,.68f,.88f,1);s.rect(x+5,44,2,h-22);s.setColor(.85f,.08f,.48f,1);s.rect(x+12,65+(x%4)*5,8,3);}
        s.setColor(.12f,.55f,.8f,1);s.rect(0,31,384,1);
        ground(s,.045f,.055f,.13f);
    }
    private void voidRealm(ShapeRenderer s,float t){
        bg(s,.018f,.008f,.055f);stars(s,t,.65f,.50f,.95f);
        s.setColor(.34f,.10f,.58f,1);s.circle(192,143,52);s.setColor(.025f,.01f,.09f,1);s.circle(192,143,42);
        s.setColor(.22f,.08f,.38f,1);
        for(int i=0;i<7;i++){float x=i*64-22+(float)Math.sin(t+i)*5;s.triangle(x,30,x+25,82+(i%3)*18,x+54,30);}
        s.setColor(.58f,.32f,.88f,1);for(int i=0;i<9;i++)s.rect((i*53+(int)(t*8))%384,75+(i*19)%90,2,13);
        ground(s,.07f,.035f,.13f);
    }
    private void amethyst(ShapeRenderer s,float t){
        bg(s,.12f,.035f,.20f);stars(s,t,.72f,.50f,.94f);
        s.setColor(.42f,.13f,.65f,1);
        for(int x=20;x<384;x+=72){s.triangle(x,30,x+22,145+(x%3)*12,x+46,30);s.triangle(x+12,30,x+22,112,x+33,30);}
        s.setColor(.27f,.08f,.40f,1);s.circle(191,137,32);s.setColor(.75f,.42f,.95f,1);s.circle(191,137,4+(float)Math.sin(t*2)*1.5f);
        ground(s,.16f,.06f,.23f);
    }
    /** Eixo: anel dourado monumental, plataformas suspensas e fragmentos de realidades. */
    private void axis(ShapeRenderer s,float t){
        bg(s,.008f,.008f,.035f);stars(s,t,.75f,.76f,1);
        s.setColor(.22f,.14f,.42f,1);s.circle(192,139,83);
        s.setColor(.95f,.68f,.20f,1);s.circle(192,139,75);
        s.setColor(.012f,.012f,.045f,1);s.circle(192,139,67);
        s.setColor(.55f,.37f,.95f,1);s.circle(192,139,58);
        s.setColor(.012f,.012f,.045f,1);s.circle(192,139,54);
        s.setColor(.72f,.55f,.25f,1);
        for(int i=0;i<8;i++){double a=t*.12+i*Math.PI/4;float x=192+(float)Math.cos(a)*92;float y=139+(float)Math.sin(a)*67;s.rect(x,y,3,3);}
        // Fragmentos: cidade, castelo, torres neon e plataformas flutuantes.
        s.setColor(.12f,.15f,.24f,1);s.rect(8,94,48,24);for(int x=12;x<54;x+=12)s.rect(x,118,6,9);
        s.setColor(.36f,.30f,.25f,1);s.rect(320,91,45,28);s.triangle(314,119,342,151,371,119);
        s.setColor(.12f,.62f,.82f,1);for(int x=75;x<120;x+=13)s.rect(x,88,5,42+(x%3)*8);
        s.setColor(.48f,.35f,.72f,1);s.rect(26,62,75,3);s.rect(284,69,74,3);s.rect(144,48,96,3);
        s.setColor(.95f,.70f,.28f,1);s.rect(44,60,35,2);s.rect(304,67,31,2);
        ground(s,.075f,.065f,.13f);
    }
    /** Reino Sombrio: lua vermelha, espigões negros, névoa magenta e árvores mortas. */
    private void shadows(ShapeRenderer s,float t){
        bg(s,.035f,.008f,.045f);stars(s,t,.34f,.13f,.30f);
        s.setColor(.52f,.015f,.10f,1);s.circle(298,160,37);s.setColor(.28f,.008f,.06f,1);s.circle(298,160,31);
        s.setColor(.075f,.018f,.085f,1);
        for(int x=-8;x<400;x+=34){s.triangle(x,30,x+17,130+(x%4)*9,x+36,30);}
        s.setColor(.12f,.025f,.12f,1);
        for(int x=22;x<384;x+=67){s.rect(x,30,3,48);s.rect(x-12,60,3,20);s.rect(x+2,68,17,3);s.rect(x-13,79,13,3);}
        // Faixas de névoa que deslizam atrás da área de combate.
        for(int i=0;i<7;i++){float x=(i*71+(t*11)%430)-35;s.setColor(.38f,.035f,.24f,.32f);s.ellipse(x,45+(i%3)*17,62,8);}
        ground(s,.075f,.025f,.075f);
    }
}