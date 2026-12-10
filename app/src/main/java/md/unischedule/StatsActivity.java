package md.unischedule;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.ProgressBar;
import java.util.HashSet;
import java.util.Set;
import java.util.Locale;
public class StatsActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        setContentView(R.layout.activity_stats);
        setTitle("Statistici");
    }
    @Override protected void onResume(){
        super.onResume();
        int[] counts=new int[7], minutesByDay=new int[7];
        int exams=0,total=0,minutes=0;
        Set<String> subjects=new HashSet<>();
        for(Lesson lesson:db.all()){
            int day=DateUtils.dayIndex(lesson.date);
            int duration=lesson.end-lesson.start;
            if(lesson.type.equals("Examen"))exams++;
            counts[day]++;
            minutesByDay[day]+=duration;
            total++;
            minutes+=duration;
            subjects.add(lesson.subject.toLowerCase(Locale.ROOT));
        }
        show(R.id.stats_total,total+" activități • "+subjects.size()+" discipline");
        show(R.id.stats_exams,"Examene: "+exams);
        show(R.id.stats_time,"Timp total: "+minutes/60+" h "+minutes%60+" min");
        int[] labels={
            R.id.stat_day_0,R.id.stat_day_1,R.id.stat_day_2,R.id.stat_day_3,R.id.stat_day_4,R.id.stat_day_5,R.id.stat_day_6
        };
        int[] bars={
            R.id.stat_bar_0,R.id.stat_bar_1,R.id.stat_bar_2,R.id.stat_bar_3,R.id.stat_bar_4,R.id.stat_bar_5,R.id.stat_bar_6
        };
        for(int i=0;i<7;i++){
            show(labels[i],Lesson.DAYS[i]+": "+counts[i]+" activități / "+minutesByDay[i]+" min");
            ProgressBar bar=findViewById(bars[i]);
            bar.setMax(Math.max(1,total));
            bar.setProgress(counts[i]);
        }
    }
    private void show(int id,String value){
        ((TextView)findViewById(id)).setText(value);
    }
}
