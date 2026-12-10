package md.unischedule;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.ArrayList;
public class LessonAdapter extends BaseAdapter {
    private final Context context;
    private final ArrayList<Lesson> lessons;
    public LessonAdapter(Context context, ArrayList<Lesson> lessons) {
        this.context=context;
        this.lessons=lessons;
    }
    public int getCount() {
        return lessons.size();
    }
    public Lesson getItem(int position) {
        return lessons.get(position);
    }
    public long getItemId(int position) {
        return getItem(position).id;
    }
    public View getView(int position, View view, ViewGroup parent) {
        if(view==null) view=LayoutInflater.from(context).inflate(R.layout.item_lesson,parent,false);
        Lesson lesson=getItem(position);
        boolean exam=lesson.type.equals("Examen");
        view.setBackgroundResource(exam?R.drawable.exam_bg:R.drawable.card_bg);
        ((TextView)view.findViewById(R.id.item_time)).setText(DateUtils.label(lesson.date)+" • "+lesson.interval());
        ((TextView)view.findViewById(R.id.item_subject)).setText(lesson.subject);
        ((TextView)view.findViewById(R.id.item_teacher)).setText(lesson.teacher+" • Sala "+lesson.room);
        TextView type=view.findViewById(R.id.item_type);
        type.setText(lesson.type+"   ›");
        type.setTextColor(exam?0xffa34b18:0xff2458a6);
        return view;
    }
}
