package com.meujogo.fighter;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.Viewport;

/** Editor 16x16: mouse pinta/apaga; teclado escolhe slots, presets e atributos. */
public final class AmetistaFormEditor {
    private static final float CELL=7f, GRID_X=28f, GRID_Y=45f;
    private final AmetistaFormRepository repository;
    private final AmetistaForm[] forms=new AmetistaForm[3];
    private final Vector3 pointer=new Vector3();
    private int slot, cursorX=8, cursorY=8, selectedAttribute;
    private boolean leftWasDown,rightWasDown;
    private String status="Clique para pintar; botão direito apaga.";

    public AmetistaFormEditor(AmetistaFormRepository repository) {
        this.repository=repository;
        for(int i=0;i<3;i++) forms[i]=repository.getForm(i);
    }
    public AmetistaForm[] copyForms() {
        AmetistaForm[] copy=new AmetistaForm[3];
        for(int i=0;i<3;i++) {
            AmetistaForm f=forms[i];
            copy[i]=new AmetistaForm(f.getName(),f.copyPixels(),f.getDamageTenths(),f.getSpeedTenths(),f.getRangeTenths(),f.getEffectTenths());
        }
        return copy;
    }
    public void update(Viewport viewport, OrthographicCamera camera) {
        if(Gdx.input.isKeyJustPressed(Keys.TAB))slot=(slot+1)%3;
        if(Gdx.input.isKeyJustPressed(Keys.NUM_1))preset("lamina");
        if(Gdx.input.isKeyJustPressed(Keys.NUM_2))preset("martelo");
        if(Gdx.input.isKeyJustPressed(Keys.NUM_3))preset("escudo");
        if(Gdx.input.isKeyJustPressed(Keys.NUM_4))preset("chicote");
        if(Gdx.input.isKeyJustPressed(Keys.NUM_5))preset("canhao");
        if(Gdx.input.isKeyJustPressed(Keys.NUM_6))preset("pernas-mola");
        if(Gdx.input.isKeyJustPressed(Keys.LEFT))cursorX=Math.max(0,cursorX-1);
        if(Gdx.input.isKeyJustPressed(Keys.RIGHT))cursorX=Math.min(15,cursorX+1);
        if(Gdx.input.isKeyJustPressed(Keys.UP))cursorY=Math.min(15,cursorY+1);
        if(Gdx.input.isKeyJustPressed(Keys.DOWN))cursorY=Math.max(0,cursorY-1);
        if(Gdx.input.isKeyJustPressed(Keys.SPACE))paint(cursorX,cursorY,!forms[slot].isPainted(cursorX,cursorY));
        if(Gdx.input.isKeyJustPressed(Keys.Z))selectedAttribute=(selectedAttribute+3)%4;
        if(Gdx.input.isKeyJustPressed(Keys.X))selectedAttribute=(selectedAttribute+1)%4;
        if(Gdx.input.isKeyJustPressed(Keys.PLUS)||Gdx.input.isKeyJustPressed(Keys.EQUALS)||Gdx.input.isKeyJustPressed(Keys.NUMPAD_ADD))adjust(1);
        if(Gdx.input.isKeyJustPressed(Keys.MINUS)||Gdx.input.isKeyJustPressed(Keys.NUMPAD_SUBTRACT))adjust(-1);

        boolean left=Gdx.input.isButtonPressed(Buttons.LEFT), right=Gdx.input.isButtonPressed(Buttons.RIGHT);
        if((left&&!leftWasDown)||(right&&!rightWasDown)) {
            pointer.set(Gdx.input.getX(),Gdx.input.getY(),0); viewport.unproject(pointer);
            int gx=(int)((pointer.x-GRID_X)/CELL),gy=(int)((pointer.y-GRID_Y)/CELL);
            if(gx>=0&&gx<16&&gy>=0&&gy<16){cursorX=gx;cursorY=gy;paint(gx,gy,left);}
        }
        leftWasDown=left;rightWasDown=right;
    }
    private void preset(String id){forms[slot]=AmetistaFormPresets.create(id);status="Preset carregado: "+forms[slot].getName();}
    private void paint(int x,int y,boolean value){
        try{forms[slot].paint(x,y,value);status=value?"Pixel adicionado.":"Pixel removido.";}
        catch(IllegalStateException e){status="Sem pontos livres: reduza um atributo primeiro.";}
    }
    private void adjust(int delta){
        AmetistaForm f=forms[slot];
        int[] values={f.getDamageTenths(),f.getSpeedTenths(),f.getRangeTenths(),f.getEffectTenths()};
        int next=values[selectedAttribute]+delta;
        if(next<0|| (delta>0&&f.getRemainingTenths()==0)){status="Orçamento insuficiente.";return;}
        values[selectedAttribute]=next;
        f.setAttributes(values[0],values[1],values[2],values[3]);
        status="Atributo atualizado.";
    }
    public void save(){repository.saveAll(forms);status="Três formas salvas em "+AmetistaFormRepository.FILE_NAME;}
    public void draw(ShapeRenderer shape,SpriteBatch batch,BitmapFont font,Viewport viewport,OrthographicCamera camera) {
        shape.setProjectionMatrix(camera.combined);
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(.025f,.018f,.07f,1);shape.rect(0,0,384,216);
        AmetistaForm f=forms[slot];
        for(int y=0;y<16;y++)for(int x=0;x<16;x++){
            shape.setColor(f.isPainted(x,y)?new Color(.72f,.34f,1f,1f):new Color(.12f,.10f,.19f,1f));
            shape.rect(GRID_X+x*CELL,GRID_Y+y*CELL,CELL-1,CELL-1);
        }
        shape.setColor(Color.WHITE);shape.rect(GRID_X+cursorX*CELL-1,GRID_Y+cursorY*CELL-1,CELL+1,CELL+1);
        shape.setColor(.75f,.35f,1f,1);shape.rect(245,GRID_Y,2,112);
        shape.end();
        batch.setProjectionMatrix(camera.combined);batch.begin();
        font.setColor(Color.WHITE);font.draw(batch,"EDITOR DE FORMAS AMETISTA",24,202);
        font.draw(batch,"TAB: slot  "+(slot+1)+" / 3     1-6: presets",150,183);
        font.draw(batch,"Forma: "+f.getName()+"   Pixels: "+f.getPixelCount()+"/100",150,160);
        font.draw(batch,"Orcamento livre: "+(f.getRemainingTenths()/10f)+" pontos",150,145);
        String[] names={"Dano","Velocidade","Alcance","Efeito"};
        int[] values={f.getDamageTenths(),f.getSpeedTenths(),f.getRangeTenths(),f.getEffectTenths()};
        for(int i=0;i<4;i++)font.draw(batch,(selectedAttribute==i?"> ":"  ")+names[i]+": "+(values[i]/10f),260,120-i*15);
        font.draw(batch,"Z/X: atributo   +/-: ajustar 0,1",150,45);
        font.draw(batch,"Setas + ESPACO: editar pixel | Mouse: pintar/apagar",24,29);
        font.draw(batch,"ENTER: salvar e voltar   ESC: voltar sem salvar",24,14);
        font.draw(batch,status,150,70);
        batch.end();
        font.setColor(Color.WHITE);
    }
}
