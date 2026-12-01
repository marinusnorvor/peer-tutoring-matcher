package tutoring.model;
import java.util.List;

public class GroupSession extends Session{
    private int maxSize;


// TODO: field: maxSize
// TODO: constructor calls super(...)
public GroupSession(String id,String status,String tutor,String subject,boolean slot,List<Tutee> participants,int maxSize){
    super(id,status,tutor,subject,slot,participants);
    this.maxSize=maxSize;
}
// TODO: getMaxSize()
public int getMaxSize(){
    return maxSize;
}
// TODO: maxParticipants() returns maxSize
@Override
public int maxParticipants(){
    return getMaxSize();
}
// TODO: validate(): at least one tutee, not above maxSize
@Override
    public boolean validate(){
        if(getTutees().size()>= 1 && getTutees().size() <= getMaxSize()){
            return true;
        }
        return false;}
// TODO: durationMinutes()
@Override
    public int durationMinutes(){
        return 60;}
    }
    