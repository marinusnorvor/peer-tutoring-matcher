package tutoring.model;
import tutoring.exception.SessionFullException; 
import java.util.List;
import java.util.ArrayList;

public abstract class Session{
private  String id;
private String status;
private String tutor;
private String subject;
private boolean slot;
private List<Tutee> participants;

public abstract int maxParticipants();

public abstract boolean validate();

public abstract int durationMinutes();

public Session(String id,String status,String tutor,String subject,boolean slot,List<Tutee> participants)
{this.id=id;
this.status=status;
this.tutor=tutor;
this.subject=subject;
this.slot=slot;
if (participants == null) {
        this.participants = new ArrayList<>();
    } else {
        this.participants = participants;
    }
}

public void addTutee(Tutee t){
    if(participants.size()>=maxParticipants()){
        throw new SessionFullException("Session is full");
    }
    participants.add(t);
}

public void cancel(){
    status= "cancelled";
}
public String getID(){
    return id;
}
public String getStatus(){
    return status;
}
public String getTutor(){
    return tutor;
}
public List<Tutee> getTutees(){
    return participants;
}

public String getSubject(){
    return subject;
}
public boolean getSlot(){
    return slot;
}
}