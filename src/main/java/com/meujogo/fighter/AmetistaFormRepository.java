package com.meujogo.fighter;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;

/** Persistência local das três formas e do desbloqueio após Kai-Ame. */
public final class AmetistaFormRepository {
    public static final String FILE_NAME = "ametista_forms.json";
    public static final class Data {
        public boolean unlocked;
        public Slot[] slots = new Slot[3];
    }
    public static final class Slot {
        public String name;
        public boolean[][] pixels;
        public int damage, speed, range, effect;
    }
    private final Json json = new Json();
    private final FileHandle file = Gdx.files.local(FILE_NAME);
    private Data data;

    public AmetistaFormRepository() { load(); }
    public void load() {
        data = new Data();
        for(int i=0;i<3;i++) data.slots[i]=toSlot(defaultForm(i));
        if(!file.exists()) return;
        try {
            Data loaded=json.fromJson(Data.class,file);
            if(loaded==null)return;
            data.unlocked=loaded.unlocked;
            if(loaded.slots!=null) for(int i=0;i<Math.min(3,loaded.slots.length);i++) {
                try { fromSlot(loaded.slots[i]); data.slots[i]=loaded.slots[i]; }
                catch(Exception ignored) { /* Mantém o preset seguro do slot inválido. */ }
            }
        } catch(Exception e) {
            Gdx.app.error("Ametista","Arquivo de formas inválido; usando predefinições.",e);
        }
    }
    public void save() {
        for(Slot slot:data.slots) fromSlot(slot).validate();
        file.writeString(json.prettyPrint(data),false,"UTF-8");
    }
    public boolean isUnlocked(){return data.unlocked;}
    public void unlock(){data.unlocked=true;save();}
    public AmetistaForm getForm(int slot){checkSlot(slot);return fromSlot(data.slots[slot]);}
    public void setForm(int slot,AmetistaForm form){checkSlot(slot);form.validate();data.slots[slot]=toSlot(form);save();}
    public void saveAll(AmetistaForm[] forms) {
        if(forms==null||forms.length!=3)throw new IllegalArgumentException("São necessários três slots");
        for(int i=0;i<3;i++){forms[i].validate();data.slots[i]=toSlot(forms[i]);}
        save();
    }
    private static void checkSlot(int slot){if(slot<0||slot>=3)throw new IndexOutOfBoundsException("Slot deve ser 0, 1 ou 2");}
    private static Slot toSlot(AmetistaForm form) {
        Slot s=new Slot();s.name=form.getName();s.pixels=form.copyPixels();
        s.damage=form.getDamageTenths();s.speed=form.getSpeedTenths();
        s.range=form.getRangeTenths();s.effect=form.getEffectTenths();return s;
    }
    private static AmetistaForm fromSlot(Slot s) {
        if(s==null||s.name==null||s.pixels==null)throw new IllegalArgumentException("Slot vazio");
        return new AmetistaForm(s.name,s.pixels,s.damage,s.speed,s.range,s.effect);
    }
    private static AmetistaForm defaultForm(int slot) {
        String id=slot==0?"lamina":slot==1?"martelo":"escudo";
        return AmetistaFormPresets.create(id);
    }
}
