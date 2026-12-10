package md.unischedule;
import android.os.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.util.*;
public class ScheduleActivity extends BaseActivity {
    EditText search;
    Spinner dates;
    Switch exams;
    CheckBox mandatory;
    TextView count;
    ListView list;
    ArrayList<Lesson> shown=new ArrayList<>();
    ArrayList<String> keys=new ArrayList<>();
    protected void onCreate(Bundle b){
        super.onCreate(b);
        setContentView(R.layout.activity_schedule);
        setTitle("Orar universitar");
        search=findViewById(R.id.search);
        dates=findViewById(R.id.dates);
        exams=findViewById(R.id.exams);
        mandatory=findViewById(R.id.mandatory);
        count=findViewById(R.id.count);
        list=findViewById(R.id.list);
        fillDates(null);
        findViewById(R.id.add).setOnClickListener(v->{
            Intent i=new Intent(this,FormActivity.class); if(!selected().isEmpty())i.putExtra("date",selected()); startActivityForResult(i,1);
        });
        findViewById(R.id.stats).setOnClickListener(v->go(StatsActivity.class));
        list.setOnItemClickListener((p,v,pos,id)->startActivityForResult(new Intent(this,DetailsActivity.class).putExtra("lesson",shown.get(pos)),2));
        dates.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onItemSelected(AdapterView<?> p,View v,int pos,long id){
                refresh();
            }
            public void onNothingSelected(AdapterView<?> p){
            }
        });
        exams.setOnCheckedChangeListener((v,c)->refresh());
        mandatory.setOnCheckedChangeListener((v,c)->refresh());
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int c,int f){
            }
            public void onTextChanged(CharSequence s,int a,int b,int c){
                refresh();
            }
            public void afterTextChanged(Editable e){
            }
        });
        if(b!=null){
            fillDates(b.getString("date"));
            search.setText(b.getString("search",""));
            exams.setChecked(b.getBoolean("exams"));
            mandatory.setChecked(b.getBoolean("mandatory"));
        }
    }
    void fillDates(String selected){
        TreeSet<String> set=new TreeSet<>();
        for(int i=7;i<=19;i++)set.add(String.format(Locale.ROOT,"2026-12-%02d",i));
        for(Lesson l:db.all())set.add(l.date);
        keys.clear();
        keys.add("");
        keys.addAll(set);
        ArrayList<String> labels=new ArrayList<>();
        labels.add("Toate datele");
        for(String k:set){
            labels.add(DateUtils.label(k));
        }
        dates.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels));
        dates.setSelection(Math.max(0,keys.indexOf(selected)));
    }
    String selected(){
        int i=dates.getSelectedItemPosition();
        return i<0?"":keys.get(i);
    }
    void refresh(){
        if(list==null)return;
        shown.clear();
        int minutes=0;
        String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);
        for(Lesson l:db.all()){
            if(!selected().isEmpty()&&!selected().equals(l.date))continue;
            if(exams.isChecked()&&!l.type.equals("Examen"))continue;
            if(mandatory.isChecked()&&!l.mandatory)continue;
            if(!(l.subject+" "+l.teacher+" "+l.room).toLowerCase(Locale.ROOT).contains(q))continue;
            shown.add(l);
            minutes+=l.end-l.start;
        }
        count.setText(shown.isEmpty()?"Nicio lecție pentru selecția curentă":shown.size()+" activități  •  "+minutes/60+" h "+minutes%60+" min");
        list.setAdapter(new LessonAdapter(this,shown));
    }
    protected void onResume(){
        super.onResume();
        fillDates(selected());
        refresh();
    }
    protected void onActivityResult(int r,int c,Intent d){
        super.onActivityResult(r,c,d);
        if(c==RESULT_OK){
            fillDates(selected());
            refresh();
            Toast.makeText(this,"Orar actualizat",Toast.LENGTH_SHORT).show();
        }
    }
    protected void onSaveInstanceState(Bundle b){
        super.onSaveInstanceState(b);
        b.putString("date",selected());
        b.putString("search",search.getText().toString());
        b.putBoolean("exams",exams.isChecked());
        b.putBoolean("mandatory",mandatory.isChecked());
    }
    public boolean onCreateOptionsMenu(Menu m){
        m.add("Resetează filtrele");
        m.add("Statistici");
        return true;
    }
    public boolean onOptionsItemSelected(MenuItem i){
        if(i.getTitle().equals("Resetează filtrele")){
            dates.setSelection(0);
            search.setText("");
            exams.setChecked(false);
            mandatory.setChecked(false);
            refresh();
            return true;
        }
        if(i.getTitle().equals("Statistici")){
            go(StatsActivity.class);
            return true;
        }
        return super.onOptionsItemSelected(i);
    }
}
