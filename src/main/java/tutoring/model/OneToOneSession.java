package tutoring.model;
import java.util.List;

public class OneToOneSession extends Session{
    public OneToOneSession(String id, String status, String tutor, String subject, boolean slot, List<Tutee> participants) {
    super(id, status, tutor, subject, slot, participants);
}
    
    @Override
    public  int maxParticipants(){
        return 1;
    }
    @Override
    public boolean validate(){
        if(getTutees().size()== 1){
            return true;
        }
            return false;}
    
    @Override
    public int durationMinutes(){
        return 60;
    }

    }  

   
