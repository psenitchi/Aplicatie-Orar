package md.unischedule;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.*;
public class DatabaseHelper extends SQLiteOpenHelper {
    public DatabaseHelper(Context c){
        super(c,"session2026.db",null,1);
    }
    public void onCreate(SQLiteDatabase d){
        d.execSQL("CREATE TABLE lessons(id INTEGER PRIMARY KEY AUTOINCREMENT, subject TEXT NOT NULL, teacher TEXT NOT NULL, room TEXT NOT NULL, day INTEGER NOT NULL CHECK(day BETWEEN 0 AND 6), start INTEGER NOT NULL, end INTEGER NOT NULL CHECK(end>start), type TEXT NOT NULL, mandatory INTEGER NOT NULL, notes TEXT NOT NULL, date TEXT NOT NULL)");
        seed(d);
    }
    public void onUpgrade(SQLiteDatabase d,int a,int b){
        throw new IllegalStateException("Migration required");
    }
    public ArrayList<Lesson> all(){
        ArrayList<Lesson> list=new ArrayList<>();
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id,subject,teacher,room,day,start,end,type,mandatory,notes,date FROM lessons ORDER BY date,start,id",null)){
            while(c.moveToNext()){
                Lesson l=new Lesson();
                l.id=c.getLong(0);
                l.subject=c.getString(1);
                l.teacher=c.getString(2);
                l.room=c.getString(3);
                l.start=c.getInt(5);
                l.end=c.getInt(6);
                l.type=c.getString(7);
                l.mandatory=c.getInt(8)==1;
                l.notes=c.getString(9);
                l.date=c.getString(10);
                l.day=DateUtils.dayIndex(l.date);
                list.add(l);
            }
        }
        return list;
    }
    public Lesson get(long id){
        for(Lesson l:all())if(l.id==id)return l;
        return null;
    }
    public boolean conflict(Lesson l){
        for(Lesson x:all())if(x.id!=l.id&&x.date.equals(l.date)&&x.start<l.end&&l.start<x.end)return true;
        return false;
    }
    public long save(Lesson l){
        ContentValues v=new ContentValues();
        v.put("date",l.date);
        v.put("subject",l.subject);
        v.put("teacher",l.teacher);
        v.put("room",l.room);
        v.put("day",DateUtils.dayIndex(l.date));
        v.put("start",l.start);
        v.put("end",l.end);
        v.put("type",l.type);
        v.put("mandatory",l.mandatory?1:0);
        v.put("notes",l.notes);
        if(l.id==0)return getWritableDatabase().insertOrThrow("lessons",null,v);
        if(getWritableDatabase().update("lessons",v,"id=?",new String[]{
            ""+l.id
        })!=1)throw new IllegalStateException("Lecția nu mai există");
        return l.id;
    }
    public void delete(long id){
        getWritableDatabase().delete("lessons","id=?",new String[]{
            ""+id
        });
    }
    void seed(SQLiteDatabase d){
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Stagiu profesional 2","Șișianu Sergiu, Mitev L.","429",0,580,670,"Examen",1,"Importat din orarul sesiunii","2026-12-07"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Limbaje de modelare","Gârlă E.","306",0,690,780,"Lecție",1,"Importat din orarul sesiunii","2026-12-07"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Limbaje de modelare","Gârlă E.","306",0,790,880,"Lecție",1,"Importat din orarul sesiunii","2026-12-07"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea Python","Mititelu V.","430",1,1000,1090,"Lecție",1,"Importat din orarul sesiunii","2026-12-08"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea Python","Mititelu V.","430",1,1100,1190,"Lecție",1,"Importat din orarul sesiunii","2026-12-08"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Limbaje de modelare","Gârlă Eugeniu, Mitev L.","306",2,900,990,"Examen",1,"Importat din orarul sesiunii","2026-12-09"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea Android","Bodrug S.","421",2,1000,1090,"Lecție",1,"Importat din orarul sesiunii","2026-12-09"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea Android","Bodrug S.","421",2,1100,1190,"Lecție",1,"Importat din orarul sesiunii","2026-12-09"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea Python","Mititelu V.","430",3,580,670,"Lecție",1,"Importat din orarul sesiunii","2026-12-10"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea Python","Mititelu V.","430",3,690,780,"Lecție",1,"Importat din orarul sesiunii","2026-12-10"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea Python","Mititelu V.","430",3,790,880,"Lecție",1,"Importat din orarul sesiunii","2026-12-10"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programare Android","Bodrug Svetlana, Mititelu V.","421",4,690,780,"Examen",1,"Importat din orarul sesiunii","2026-12-11"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea Python","Mititelu V.","430",4,790,880,"Lecție",1,"Importat din orarul sesiunii","2026-12-11"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Internet of Things","Șișianu S.","306",5,690,780,"Lecție",1,"Importat din orarul sesiunii","2026-12-12"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Internet of Things","Șișianu S.","306",5,790,880,"Lecție",1,"Importat din orarul sesiunii","2026-12-12"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea avansată","Bodrug S.","421",0,790,880,"Lecție",1,"Importat din orarul sesiunii","2026-12-14"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea avansată","Bodrug S.","421",0,900,990,"Lecție",1,"Importat din orarul sesiunii","2026-12-14"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea avansată","Bodrug S.","421",1,790,880,"Lecție",1,"Importat din orarul sesiunii","2026-12-15"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea avansată","Bodrug S.","421",1,900,990,"Lecție",1,"Importat din orarul sesiunii","2026-12-15"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea avansată","Bodrug S.","421",2,690,780,"Lecție",1,"Importat din orarul sesiunii","2026-12-16"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea avansată","Bodrug S.","421",2,790,880,"Lecție",1,"Importat din orarul sesiunii","2026-12-16"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea avansată","Bodrug S.","421",3,790,880,"Lecție",1,"Importat din orarul sesiunii","2026-12-17"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Programarea avansată","Bodrug S.","421",3,900,990,"Lecție",1,"Importat din orarul sesiunii","2026-12-17"
        });
        d.execSQL("INSERT INTO lessons(subject,teacher,room,day,start,end,type,mandatory,notes,date) VALUES(?,?,?,?,?,?,?,?,?,?)",new Object[]{
            "Internet of Things","Șișianu Sergiu, Mitev L.","429",4,900,990,"Examen",1,"Importat din orarul sesiunii","2026-12-18"
        });
    }
}
