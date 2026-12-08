package com.meujogo.fighter;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Gera uma folha de sprites pixel-art para os especiais sem tocar nas folhas
 * originais dos lutadores. Sao 12 animacoes de 6 quadros, em celulas de 32 px.
 */
public final class MoveEffectSprite {
    private static final int COLUMNS = 6;
    private static final int ROWS = 14;
    private static final int CELL = 32;
    private final Texture texture;
    private final TextureRegion[][] frames;

    public MoveEffectSprite() {
        Pixmap sheet = new Pixmap(COLUMNS * CELL, ROWS * CELL, Pixmap.Format.RGBA8888);
        sheet.setBlending(Pixmap.Blending.None);
        for (int row = 0; row < ROWS; row++) {
            for (int frame = 0; frame < COLUMNS; frame++) {
                drawFrame(sheet, row, frame);
            }
        }
        texture = new Texture(sheet);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        frames = TextureRegion.split(texture, CELL, CELL);
        sheet.dispose();
    }

    private void drawFrame(Pixmap p, int row, int frame) {
        int ox = frame * CELL, oy = row * CELL;
        int cx = 16, cy = 16, spread = 4 + frame * 2;
        int primary = primaryColor(row), highlight = highlightColor(row), shadow = shadowColor(row);
        if (row == 0 || row == 2 || row == 8) {
            setColor(p,primary); p.fillTriangle(ox+5,oy+27,ox+cx+spread,oy+4,ox+cx+spread+3,oy+8);
            setColor(p,highlight); p.drawLine(ox+8,oy+26,ox+cx+spread+2,oy+7);
            p.drawLine(ox+9,oy+26,ox+cx+spread+2,oy+9);
        } else if (row == 1) {
            int radius=3+frame*2;
            for(int k=0;k<3;k++) {
                int x=ox+cx+(k-1)*5, y=oy+cy+(k%2)*3;
                setColor(p,k%2==0?primary:highlight);
                p.fillCircle(x,y,radius/2);
            }
        } else if (row == 3) {
            int radius=3+frame*2;
            setColor(p,primary); p.drawCircle(ox+cx,oy+cy,radius);
            p.drawCircle(ox+cx,oy+cy,Math.max(1,radius-2));
            setColor(p,highlight); p.drawLine(ox+cx-8,oy+cy+8,ox+cx+8,oy+cy+8-frame);
        } else if (row == 4) {
            for(int k=0;k<3;k++) {
                int x=ox+cx-6+frame+k*5;
                setColor(p,k%2==0?primary:highlight);
                p.drawLine(x-3,oy+5,x+1,oy+cy-3);
                p.drawLine(x+1,oy+cy-3,x-2,oy+cy+1);
                p.drawLine(x-2,oy+cy+1,x+3,oy+27);
            }
        } else if (row == 5 || row == 6 || row == 10) {
            int radius=3+frame*2;
            setColor(p,primary); p.drawCircle(ox+cx,oy+cy,radius);
            p.drawCircle(ox+cx,oy+cy,Math.max(1,radius-3));
            setColor(p,highlight); p.drawCircle(ox+cx,oy+cy,Math.max(1,radius-5));
            setColor(p,shadow); p.fillRectangle(ox+cx-1,oy+cy-1,3,3);
        } else if (row == 7) {
            for(int k=0;k<4;k++) {
                int x=ox+5+frame*2+k*4, y=oy+cy+(k%2)*3-2;
                setColor(p,k%2==0?primary:highlight);
                p.drawLine(x,y,x+4,y-3); p.drawLine(x+4,y-3,x+8,y+2);
            }
            setColor(p,highlight); p.fillTriangle(ox+27,oy+cy,ox+21,oy+cy-5,ox+24,oy+cy+6);
        } else if (row == 9) {
            for(int k=0;k<3;k++) {
                int x=ox+cx-6+frame+k*5, y=oy+cy+(k%2)*5-2;
                setColor(p,k%2==0?primary:highlight);
                p.fillTriangle(x,y-6,x+3,y+2,x-2,y+5);
            }
        } else if (row == 11) {
            for(int k=0;k<3;k++) {
                int x=ox+cx-6+frame+k*6;
                setColor(p,k%2==0?primary:highlight);
                p.drawLine(x,oy+5,x+2,oy+cy);
                p.drawLine(x+2,oy+cy,x-1,oy+27);
            }
            setColor(p,highlight); p.fillCircle(ox+cx,oy+cy,2+frame/2);
        } else if (row == 12) {
            int radius=5+frame*2;
            setColor(p,primary); p.fillCircle(ox+cx,oy+cy,radius);
            setColor(p,highlight); p.drawCircle(ox+cx,oy+cy,radius+3);
            for(int k=0;k<4;k++) {
                int angle=frame*8+k*90;
                int dx=(int)(Math.cos(Math.toRadians(angle))*15);
                int dy=(int)(Math.sin(Math.toRadians(angle))*15);
                p.drawLine(ox+cx+dx/2,oy+cy+dy/2,ox+cx+dx,oy+cy+dy);
            }
        } else if (row == 13) {
            for(int k=0;k<4;k++) {
                int x=ox+3+k*7+frame;
                int y=oy+cy+(k%2==0?-5:5);
                setColor(p,k%2==0?primary:shadow);
                p.drawLine(x,y,x+5,y-4);
                p.drawLine(x+5,y-4,x+10,y+3);
            }
            setColor(p,highlight); p.fillCircle(ox+cx+frame,oy+cy,2);
        }
        if ((row & 1)==1) {
            setColor(p,highlight);
            p.fillRectangle(ox+4+frame*2,oy+cy+6,2,2);
        }
    }

    private int primaryColor(int row) {
        if(row<2) return rgba(.70f,.49f,.27f,.94f);
        if(row<4) return rgba(.96f,.84f,.40f,.98f);
        if(row<6) return rgba(.32f,.86f,.96f,.96f);
        if(row<8) return rgba(.59f,.38f,.90f,.96f);
        if(row<10) return rgba(.65f,.44f,.89f,.96f);
        if(row<13) return rgba(.96f,.78f,.32f,.98f);
        return rgba(.70f,.14f,.30f,.96f);
    }
    private int highlightColor(int row) {
        if(row<2) return rgba(.94f,.79f,.51f,1f);
        if(row<4) return rgba(1f,.97f,.77f,1f);
        if(row<6) return rgba(.95f,1f,1f,1f);
        if(row<10) return rgba(.86f,.76f,1f,1f);
        if(row<13) return rgba(1f,1f,1f,1f);
        return rgba(.96f,.50f,.63f,1f);
    }
    private int shadowColor(int row) {
        if(row<2) return rgba(.40f,.27f,.17f,.94f);
        if(row<4) return rgba(.75f,.53f,.16f,.96f);
        if(row<6) return rgba(.16f,.48f,.70f,.96f);
        if(row<10) return rgba(.34f,.20f,.56f,.96f);
        if(row<13) return rgba(.60f,.39f,.12f,.96f);
        return rgba(.27f,.03f,.12f,.96f);
    }
    private void setColor(Pixmap p,int rgba) {
        p.setColor(((rgba>>>24)&255)/255f,((rgba>>>16)&255)/255f,((rgba>>>8)&255)/255f,(rgba&255)/255f);
    }
    private int rgba(float r,float g,float b,float a) {
        return (Math.max(0,Math.min(255,(int)(r*255)))<<24) |
               (Math.max(0,Math.min(255,(int)(g*255)))<<16) |
               (Math.max(0,Math.min(255,(int)(b*255)))<<8) |
               Math.max(0,Math.min(255,(int)(a*255)));
    }

    public void draw(SpriteBatch batch, Fighter fighter) {
        if(fighter==null || !fighter.isSpecial()) return;
        int row=rowFor(fighter.getCurrentMoveId());
        if(row<0) return;
        int total=Math.max(1,fighter.getAttackTotalFrames());
        int frame=Math.min(COLUMNS-1,fighter.getAttackFrame()*COLUMNS/total);
        TextureRegion region=frames[row][frame];
        float width=32f,height=32f;
        float x=fighter.facing>=0?fighter.x+Fighter.W-5f:fighter.x-width+5f;
        float y=fighter.y+8f;
        if(fighter.facing>=0) batch.draw(region,x,y,width,height);
        else batch.draw(region,x+width,y,-width,height);
    }

    private int rowFor(String id) {
        if(id==null) return -1;
        switch(id) {
            case "rival:1": return 0;
            case "rival:1:alt": return 1;
            case "rival:2": return 2;
            case "rival:2:alt": return 3;
            case "rival:3": return 4;
            case "rival:3:alt": return 5;
            case "rival:4": return 6;
            case "rival:4:alt": return 7;
            case "rival:5": return 8;
            case "rival:5:alt": return 9;
            case "boss:zenith": return 10;
            case "boss:zenith:alt": return 11;
            case "kai:solar": return 12;
            case "shadow:mare": return 13;
            default: return -1;
        }
    }

    public void dispose() { texture.dispose(); }
}
