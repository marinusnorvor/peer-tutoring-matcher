// ===== tutoring.model/ExamPrepSession =====
package tutoring.model;
import java.time.LocalDate;
import java.util.List;
// TODO: fields: examDate, topics
public class ExamPrepSession extends Session{
    private static final int MAX_PARTICIPANTS = 10;
    private LocalDate examDate;
    private List<String> topics;

// TODO: constructor calls super(...)
public ExamPrepSession(String id,String status,String tutor,String subject,boolean slot,List<Tutee> participants,LocalDate examDate,List<String> topics){
    super(id,status,tutor,subject,slot,participants);
    this.examDate=examDate;
    this.topics=topics;
}
// TODO: getExamDate() and getTopics()
public LocalDate getExamDate(){
    return examDate;
}
public List<String> getTopics(){
    return topics;
}
// TODO: the three overridden methods (this is the last one to polish)
@Override
public int maxParticipants(){
    return MAX_PARTICIPANTS;
}
@Override
public boolean validate(){
    if(getTutees().size()>=1 && getTutees().size()<=maxParticipants()){
        return true;
    }
    return false;}
@Override
public int durationMinutes(){
        return 60;
    }
}