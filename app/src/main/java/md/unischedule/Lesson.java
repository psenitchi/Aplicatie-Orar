package md.unischedule;
import java.io.Serializable;
public class Lesson implements Serializable {
    public String date;
    public long id;
    public String subject,teacher,room,type,notes;
    public int day,start,end;
    public boolean mandatory;
    public static final String[] DAYS={
        "Luni","Marți","Miercuri","Joi","Vineri","Sâmbătă","Duminică"
    };
    public static String time(int m){
        return String.format(java.util.Locale.ROOT,"%02d:%02d",m/60,m%60);
    }
    public String dateLabel(){
        return date.substring(8)+"."+date.substring(5,7)+"."+date.substring(0,4);
    }
    public String interval(){
        return time(start)+" – "+time(end);
    }
    public String validate(){
        if(subject.trim().isEmpty()||teacher.trim().isEmpty()||room.trim().isEmpty())return "Completați disciplina, profesorul și sala.";
        if(date==null||!date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))return "Selectează data.";
        if(day<0||day>6||start<0||end>1439||end<=start)return "Interval orar invalid.";
        return null;
    }
}
