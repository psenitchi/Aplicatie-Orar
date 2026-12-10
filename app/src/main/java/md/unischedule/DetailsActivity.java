package md.unischedule;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.widget.ImageView;
import android.widget.TextView;
public class DetailsActivity extends BaseActivity {
    private long id;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_details);
        setTitle("Detaliile lecției");
        Lesson lesson=(Lesson)getIntent().getSerializableExtra("lesson");
        if(lesson==null){
            finish();
            return;
        }
        id=lesson.id;
    }
    @Override protected void onResume(){
        super.onResume();
        if(isFinishing())return;
        Lesson lesson=db.get(id);
        if(lesson==null){
            finish();
            return;
        }
        ImageView image=findViewById(R.id.image);
        image.setImageResource(lesson.type.equals("Examen")?android.R.drawable.ic_menu_edit:android.R.drawable.ic_menu_agenda);
        image.setContentDescription(lesson.type);
        show(R.id.detail_subject,lesson.subject);
        show(R.id.detail_type,lesson.type+(lesson.mandatory?" • Obligatorie":" • Opțională"));
        show(R.id.detail_teacher,"Profesor: "+lesson.teacher);
        show(R.id.detail_room,"Sala: "+lesson.room);
        show(R.id.detail_date,DateUtils.label(lesson.date)+" • "+lesson.interval());
        show(R.id.detail_duration,"Durată: "+(lesson.end-lesson.start)+" minute");
        show(R.id.detail_notes,"Observații: "+lesson.notes);
        findViewById(R.id.modify).setOnClickListener(v->startActivityForResult(new Intent(this,FormActivity.class).putExtra("lesson",lesson),1));
        findViewById(R.id.delete).setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Ștergere lecție").setMessage("Ștergi disciplina "+lesson.subject+"?").setNegativeButton("Anulează",null).setPositiveButton("Șterge",(d,w)->{
            db.delete(id);setResult(RESULT_OK);finish();
        }).show());
    }
    private void show(int id,String value){
        ((TextView)findViewById(id)).setText(value);
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(result==RESULT_OK)setResult(RESULT_OK,data);
    }
}
