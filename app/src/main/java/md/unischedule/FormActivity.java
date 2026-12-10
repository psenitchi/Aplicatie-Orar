package md.unischedule;
import android.app.*;
import android.os.*;
import android.content.*;
import android.widget.*;
public class FormActivity extends BaseActivity {
    EditText subject,teacher,room,notes;
    TextView dayLabel;
    String date="2026-12-07";
    Button dateButton;
    RadioGroup types;
    CheckBox mandatory;
    Button startButton,endButton;
    int start=480,end=570;
    long id;
    boolean saved;
    protected void onCreate(Bundle b){
        super.onCreate(b);
        setContentView(R.layout.activity_form);
        Lesson l=(Lesson)getIntent().getSerializableExtra("lesson");
        setTitle(l==null?"Adaugă lecție":"Modifică lecția");
        subject=findViewById(R.id.subject);
        teacher=findViewById(R.id.teacher);
        room=findViewById(R.id.room);
        notes=findViewById(R.id.notes);
        dayLabel=findViewById(R.id.day_label);
        dateButton=findViewById(R.id.date_button);
        types=findViewById(R.id.types);
        mandatory=findViewById(R.id.mandatory);
        startButton=findViewById(R.id.start_button);
        endButton=findViewById(R.id.end_button);
        types.check(R.id.type_0);
        mandatory.setChecked(true);
        if(l!=null){
            id=l.id;
            date=l.date;
            start=l.start;
            end=l.end;
            subject.setText(l.subject);
            teacher.setText(l.teacher);
            room.setText(l.room);
            notes.setText(l.notes);
            mandatory.setChecked(l.mandatory);
            for(int i=0;i<types.getChildCount();i++){
                RadioButton radio=(RadioButton)types.getChildAt(i);
                if(radio.getText().toString().equals(l.type))types.check(radio.getId());
            }
        }
        else if(getIntent().hasExtra("date"))date=getIntent().getStringExtra("date");
        updateDate();
        updateTimes();
        dateButton.setOnClickListener(v->pickDate());
        startButton.setOnClickListener(v->pick(true));
        endButton.setOnClickListener(v->pick(false));
        findViewById(R.id.save).setOnClickListener(v->save());
        findViewById(R.id.cancel).setOnClickListener(v->onBackPressed());
        if(b!=null){
            date=b.getString("date",date);
            updateDate();
            start=b.getInt("start",start);
            end=b.getInt("end",end);
            subject.setText(b.getString("subject"));
            teacher.setText(b.getString("teacher"));
            room.setText(b.getString("room"));
            notes.setText(b.getString("notes"));
            mandatory.setChecked(b.getBoolean("mandatory"));
            types.check(types.getChildAt(b.getInt("type")).getId());
            updateTimes();
        }
    }
    void updateDate(){
        dateButton.setText(DateUtils.label(date));
        dayLabel.setText(DateUtils.label(date));
    }
    void pickDate(){
        String[] a=date.split("-");
        DatePickerDialog dialog = new DatePickerDialog(this,(v,y,m,d)->{
            date=DateUtils.isoDate(y,m,d);updateDate();
        },Integer.parseInt(a[0]),Integer.parseInt(a[1])-1,Integer.parseInt(a[2]));
        dialog.getDatePicker().setFirstDayOfWeek(java.util.Calendar.MONDAY);
        dialog.show();
    }
    void pick(boolean first){
        int m=first?start:end;
        new TimePickerDialog(this,(v,h,min)->{
            if(first)start=h*60+min;else end=h*60+min;updateTimes();
        },m/60,m%60,true).show();
    }
    void updateTimes(){
        startButton.setText("Început: "+Lesson.time(start));
        endButton.setText("Sfârșit: "+Lesson.time(end));
    }
    Lesson value(){
        Lesson l=new Lesson();
        l.date=date;
        l.id=id;
        l.subject=subject.getText().toString().trim();
        l.teacher=teacher.getText().toString().trim();
        l.room=room.getText().toString().trim();
        l.notes=notes.getText().toString().trim();
        l.day=DateUtils.dayIndex(date);
        l.start=start;
        l.end=end;
        l.mandatory=mandatory.isChecked();
        l.type=((RadioButton)types.findViewById(types.getCheckedRadioButtonId())).getText().toString();
        return l;
    }
    void save(){
        Lesson l=value();
        String error=l.validate();
        if(error==null&&db.conflict(l))error="Există deja o lecție în acest interval.";
        if(error!=null){
            new AlertDialog.Builder(this).setTitle("Verifică datele").setMessage(error).setPositiveButton("OK",null).show();
            return;
        }
        try{
            l.id=db.save(l);
            saved=true;
            setResult(RESULT_OK,new Intent().putExtra("lesson_id",l.id));
            finish();
        }
        catch(RuntimeException e){
            new AlertDialog.Builder(this).setMessage("Salvarea a eșuat.").setPositiveButton("OK",null).show();
        }
    }
    public void onBackPressed(){
        if(saved){
            finish();
            return;
        }
        new AlertDialog.Builder(this).setMessage("Renunți la formular fără salvare?").setNegativeButton("Continuă editarea",null).setPositiveButton("Renunță",(d,w)->finish()).show();
    }
    protected void onSaveInstanceState(Bundle b){
        super.onSaveInstanceState(b);
        Lesson l=value();
        b.putString("date",date);
        b.putInt("start",start);
        b.putInt("end",end);
        b.putString("subject",l.subject);
        b.putString("teacher",l.teacher);
        b.putString("room",l.room);
        b.putString("notes",l.notes);
        b.putInt("day",l.day);
        b.putBoolean("mandatory",l.mandatory);
        b.putInt("type",types.indexOfChild(types.findViewById(types.getCheckedRadioButtonId())));
    }
}
