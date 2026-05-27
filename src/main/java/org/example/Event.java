package org.example;

import java.time.LocalDateTime; //αυτη η βιβλιοθηκη προσθετει ημερα και ωρα
import java.time.LocalTime;
import java.util.UUID; //αυτη η βιβλιοθηκη αναπαρηστα ενα μοναδικο ID

//δημηουργουμε μια κλαση που αναπαρηστα ολα τα γεγονοτα
public class Event {

    private LocalDateTime dateTime; //η ημερομηνια που εχουμε αναθεσει στο Event
    private String title;  //τιτλος γεγονοτος
    private String description; //περιγραφη γεγονοτος
    private UUID uid;   //μοναδικο ID γεγονοτος
    public static final LocalDateTime NOW= LocalDateTime.now();

    //κατασκευαστης αρχηκοποιησης
    public Event() {
        this.title="";
        this.description="";
        this.dateTime=NOW;
    }

    // δημηουργουμε μια μεθοδο που οριζει την ημερα και την ωρα του γεγονοτος
    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    // δημηουργουμε μια μεθοδο που επιστρεφει την ημερα και την ωρα του γεγονοτος
    public LocalDateTime getDateTime() {
        return this.dateTime;
    }

    // δημηουργουμε μια μεθοδο που οριζει τον τιτλο του γεγονοτος
    public void setTitle(String title) {
        this.title = title;
    }

    //δημηουργουμε μια μεθοδο που επιστρεφει τον τιτλο του γεγονοτος
    public String getTitle() {
        return title;
    }

    //δημηουργουμε μια μεθοδο που οριζει την περιγραφη του γεγονοτος
    public void setDescription(String description) {
        this.description = description;
    }

    // δημηουργουμε μια μεθοδο που επιστρεφει την περιγραφη του γεγονοτος
    public String getDescription() {
        return description;
    }

    //δημηουργουμε μια μεθοδο που επιστρεφει το μοναδικο ID του γεγονοτος
    public UUID getUid() {
        return uid;
    }

    //δημηουργουμε μια μεθοδο που οριζει το μοναδικο ID του γεγονοτος
    public void setUid(UUID uid) {
        this.uid = uid;
    }

    //δημηουργουμε μια μεθοδο που κανει formatting τα αντικειμενα που αναπαρηστουν την ωρα και την ημερα σε μορφη ICS
    public String DTtoIcs(LocalDateTime dt) {
        String dateToIcs, timeToIcs, finalStatement; //dateToIcs - reformatted ημερομηνια, timeToIcs - reformatted ωρα, finalStatement - για λογους readablity
        dateToIcs = String.format("%04d", dt.getYear()) + String.format("%02d", dt.getMonthValue())
                + String.format("%02d", dt.getDayOfMonth()); //κανει format τη χρονια, τον μηνα, και την ημερα
        timeToIcs = String.format("%02d", dt.getHour()) + String.format("%02d", dt.getMinute())
                + String.format("%02d", dt.getSecond()); //κανει format την ωρα, τα λεπτα, τα δευτερολεπτα
        finalStatement = dateToIcs + "T" + timeToIcs;
        return finalStatement;
    }

    //δημηουργουμε μια μεθοδο που επιστρεφει τα αντικειμενα ως χαρακτηρες
    @Override
    public String toString() {
        return "Title: " + this.getTitle() + "\n" +
                "Description: " + this.getDescription() + "\n" +
                "UID: " + this.getUid().toString() + "\n" +
                "Date/time set for: " + this.getDateTime() + "\n";
    }

    //δημηουργουμε μια μεθοδο που εμφανιζει τα αντικειμενα σε μορφη ICS
    public String toIcs() {
        String toWrite;
        //vevent
        toWrite = "BEGIN:VEVENT\n" +
                "UID:" + this.getUid().toString() + "\n" +
                "CREATED:" + this.DTtoIcs(this.getDateTime()) + "\n" +
                "SUMMARY:" + this.getTitle() + "\n" +
                "DESCRIPTION:" + this.getDescription() + "\n" +
                "END:VEVENT" + "\n";
        return toWrite;
    }

}

//δημηουργουμε μια υποκλαση ραντεβου η οποια κληρονομει απο την υπερκλαση Event
class Appointment extends Event {

    private LocalDateTime startDt; //μεταβλητη της ημερομηνιας και της ωρας εναρξης του ραντεβου
    private LocalDateTime duration; //μεταβλητη της διαρκειας του ραντεβου

    //κατασκευαστης του ραντεβου που κληρονομει απο την υπερκλαση Event
    public Appointment(){
        super();
        startDt= NOW;
        duration= NOW;
    }

    //δημηουργουμε μια μεθοδο που οριζει τη διαρκεια του ραντεβου
    void setDuration(LocalDateTime duration) {
        this.duration = duration;
    }

    //δημηουργουμε μια μεθοδο που επιστρεφει τη διαρκεια του ραντεβου
    LocalDateTime getDuration() {
        return duration;
    }

    //δημηουργουμε μια μεθοδο που επιστρεφει την ημερομηνια και την ωρα εναρξης του ραντεβου
    public LocalDateTime getStartDt() {
        return startDt;
    }

    //δημηουργουμε μια μεθοδο που οριζει την ημερομηνια και την ωρα εναρξης του ραντεβου
    public void setStartDt(LocalDateTime startDt) {
        this.startDt = startDt;
    }

    //δημηουργουμε μια μεθοδο που εμφανιζει τα αντικειμενα σε μορφη ICS
    public String toIcs(){
        String toWrite;
        //vevent
        toWrite = "BEGIN:VEVENT\n" +
                "UID:" + this.getUid().toString() + "\n" +
                "CREATED:" + this.DTtoIcs(this.getDateTime()) + "\n" +
                "DTSTART:" + this.DTtoIcs(this.getStartDt()) + "\n" +
                "DURATION:" + this.durationToIcal(this.getDuration()) + "\n" +
                "SUMMARY:" + this.getTitle() + "\n"+
                "DESCRIPTION:" + this.getDescription() + "\n"+
                "END:VEVENT";
        return toWrite;
    }

    //δημηουργουμε μια μεθοδο που κανει format τη διαρκεια σε μορφη ICS
    private String durationToIcal(LocalDateTime duration){
        String toReturn;
        //P day time χωρις κενα
        //η ωρα ειναι hour minute second
        // PdDThHmMsS
        toReturn= "P" + Integer.toString(duration.getDayOfYear()) + "D" + "T" + Integer.toString(duration.getHour()) + "H"
                + Integer.toString(duration.getMinute()) + "M" + Integer.toString(duration.getSecond()) + "S" ; // κανει μετατροπη τα integers σε strings στο format του ICS
        return toReturn;
    }

    //δημηουργουμε μια μεθοδο που επιστρεφει τα ραντεβου στο επιθημητο String
    @Override
    public String toString(){
        return "Title: "+this.getTitle()+"\n"+
                "Description: "+this.getDescription()+"\n"+
                "UID: "+this.getUid().toString()+"\n"+
                "Date/time set for: "+this.getDateTime()+"\n"+
                "Appointment start: "+this.getStartDt()+"\n"+
                "Appointment duration: "+this.getDuration()+"\n";
    }

}


//δημηουργουμε μια υποκλαση εργασια η οποια κληρονομει απο την υπερκλαση Event
class Task extends Event {
    //vtodo
    //due
    //completed

    private boolean finished;   //μεταβλητη που δειχνει την κατασταση της εργασιας (DUE, COMPLETED)
    private LocalDateTime deadline; //μεταβλητη που δειχνει την προθεσμια της εργασιας (DTEND)

    //κατασκευαστης της εργασιας που κληρονομει απο την υπερκλαση Event
    public Task() {
        super();
        deadline= NOW;
        finished= false;
    }

    //δημηουργουμε μια μεθοδο που επιστρεφει την κατασταση εργασιας
    public boolean isFinished() {
        return finished;
    }

    //δημηουργουμε μια μεθοδο που ελεγχει αν εχει ολοκληρωθει η εργασια
    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    //δημηουργουμε μια μεθοδο που επιστρεφει την προθεσμια της εργασιας
    public LocalDateTime getDeadline() {
        return deadline;
    }

    //δημηουργουμε μια μεθοδο που οριζει την προθεσμια της εργασιας
    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    //δημηουργουμε μια μεθοδο που εμφανιζει τα αντικειμενα σε μορφη ICS
    public String toIcs(){
        String toWrite;
        //vtodo
        toWrite = "BEGIN:VTODO\n" +
                "UID:" + this.getUid().toString() + "\n" +
                "CREATED:" + this.DTtoIcs(this.getDateTime()) + "\n" +
                "DUE:" + this.DTtoIcs(this.getDeadline()) + "\n" +
                "SUMMARY:" + this.getTitle() + "\n"+
                "DESCRIPTION:" + this.getDescription() + "\n"+
                "END:VTODO";
        return toWrite;
    }

    //δημηουργουμε μια μεθοδο που επιστρεφει τις εργασιες στο επιθημητο String
    @Override
    public String toString(){

        return "Title: "+this.getTitle()+"\n"+
                "Description: "+this.getDescription()+"\n"+
                "UID: "+this.getUid().toString()+"\n"+
                "Date/time set for: "+this.getDateTime()+"\n"+
                "Task deadline: "+this.getDeadline()+"\n"+
                "Finished: "+this.isFinished();
    }

}

