package org.example;

import java.io.*; //αυτη η βιβλιοθηκη χρησημοποιειται για το Input/Output δεδομενων
import java.nio.file.Files; //χρησημοποιειται για διαχηρηση δεδομενων σε αρχεια
import java.nio.file.Path; //χρησημοποιειται για την αναπαραστσαση του μονοπατιου στον υπολογιστη
import java.nio.file.Paths;
import java.nio.file.attribute.FileAttribute; //χρησημοποιειται για την αναπαρασταση ρευματων εισοδου/εξοδου
import java.time.DateTimeException;
import java.time.LocalDate; //χρησημοποιειται για να προσθετει ημερα
import java.time.LocalDateTime; //χρησημοποιειται για να προσθετει ημερα και ωρα
import java.time.LocalTime; //χρησημοποιειται για να προσθετει ωρα
import java.util.ArrayList; //χρησημοποιειται για να παρεχει υλοποιησεις του πινακα δυναμικου μεγεθους.
import java.util.Comparator; //xrhsimopoieitai gia to sorting
import java.util.Scanner; //χρησιμοποιειται για την αναγνωση εισοδου απο τον χρηστη η αρχειο.
import java.util.UUID; //χρησημοποιειται για να αναπαραστησει ενα μοναδικο ID


//δημηουργουμε μια κλαση Calendar
public class Calendar {
    private String Name; //τιτλος του ημερολογιου
    private String Description; //περιγραφη του ημερολογιου
    private ArrayList<Event> events; //λιστα με ολα τα γεγονοτα
    private String path; //path tou calendar file

    //κατασκευαστης με παραμετρους για την κλαση Calendar, δεχεται ενα ονομα και μια περιγραφη ως παραμετρους και,
    //αρχικοποιει το ονομα, την περιγραφη και δημιουργει μια νεα αδεια λιστα γεγονοτων
    public Calendar() {
        this.Name = "";
        this.Description = "";
        this.events = new ArrayList<Event>();
    }

    //κατασκευαστης για τη δημιουργια αντικειμενου Calendar με καθορισμενο ονομα και περιγραφη,
    //δημιουργει ενα νεο ημερολογιο με τα δοθεντα ονομα και περιγραφη, ενω αρχικοποιει τη λιστα των γεγονοτων ως αδεια
    public Calendar(String Name, String Description) {
        this.Name = Name;
        this.Description = Description;
        this.events = new ArrayList<>();
    }

    //δημηουργουμε μια μεθοδο που επιστρεφει τον τιτλο του ημερολογιου
    public String getName() {
        return Name;
    }

    //δημηουργουμε μια μεθοδο που οριζει τον τιτλο
    public void setName(String name) {
        this.Name = name;
    }

    //δημηουργουμε μια μεθοδο που επιστρεφει την περιγραφη
    public String getDescription() {
        return Description;
    }

    //δημηουργουμε μια μεθοδο που οριζει την περιγραφη
    public void setDescription(String description) {
        this.Description = description;
    }

    public String getPath(){
        return path;
    }

    public void setPath(String path){
        this.path=path;
    }

    //δημηουργουμε μια μεθοδο που επιστρεφει τη λιστα με τα γεγονοτα που ανηκουν στο ημερολογιο
    public ArrayList<Event> getEvents() {
        return events;
    }

    //δημηουργουμε μια μεθοδο που οριζει τη λιστα των γεγονοτων για αυτο το ημερολογιο
    public void setEvents(ArrayList<Event> events) {
        this.events = events;
    }

    //δημηουργουμε μια μεθοδο που προσθετει ενα γεγονος στη λιστα των γεγονοτων του ημερολογιου
    public void addEvent(Event event) {
        this.events.add(event);
    }

    //δημηουργουμε μια μεθοδο που αφαιρει ενα γεγονος απο την λιστα των γεγονοτων του ημερολογιου
    public void removeEvent(Event event) {
        this.events.remove(event);
    }

    //δημιουργουμε μια μεθοδο που αποθηκευει το ημερολογιο σε μορφη ICS
    public void saveIcs() throws CalendarSaveFailureException {
        //ελεγχος αν υπαρχει το αρχειο, αν δεν υπαρχει το δημιουργουμε
        String filename= path;
        if (Files.notExists(Paths.get(filename))) {
            try {
                System.err.println("Will create file "+filename);
                Files.createFile(Paths.get(filename));
            } catch (IOException e) {
                System.err.println("Error in file creation.");
                throw new CalendarSaveFailureException();
            }
        }
        File file = new File(filename);
        try {
            PrintWriter writer = new PrintWriter(file);
            String calStart = "BEGIN:VCALENDAR\n" +
                    "VERSION:2.0\n" +
                    "PRODID:-//HUA//NONSGML oop2023//GR";
            String calEnd = "END:VCALENDAR";
            //start
            writer.println(calStart);
            //events
            for (Event event : this.events) {
                if (event instanceof Task) {
                    writer.println( ((Task)event).toIcs() );
                } else if (event instanceof Appointment) {
                    writer.println( ((Appointment)event).toIcs() );
                }else{
                    writer.println(event.toIcs());
                }
            }
            //end
            writer.println(calEnd);

            writer.close();

        } catch (FileNotFoundException e) {
            System.err.println("Error finding file " + filename);
            throw new CalendarSaveFailureException();
        }
    }

    private LocalDateTime icsToLDT(String ics) {

        //yyyymmddThhmmss
        //index jekinaei apto mhden
        //startindex to exact gramma
        //endindex mia thesh pisw

        int year = Integer.parseInt(ics.substring(0, 4));
        int month = Integer.parseInt(ics.substring(4, 6));
        int day = Integer.parseInt(ics.substring(6, 8));
        int hour = Integer.parseInt(ics.substring(9, 11));
        int min = Integer.parseInt(ics.substring(11, 13));
        int sec = Integer.parseInt(ics.substring(13, 15));

        return LocalDateTime.of(year, month, day, hour, min, sec);

    }

    private LocalDateTime icsDurToLDT(String ics) {
        //PdDThHmMsS
        int day = Integer.parseInt(ics.substring(ics.indexOf('P') + 1, ics.indexOf('D')));
        int hour = Integer.parseInt(ics.substring(ics.indexOf('T') + 1, ics.indexOf('H')));
        int min = Integer.parseInt(ics.substring(ics.indexOf('H') + 1, ics.indexOf('M')));
        int sec = Integer.parseInt(ics.substring(ics.indexOf('M') + 1, ics.indexOf('S')));

        LocalDate date = LocalDate.ofYearDay(0, day);
        LocalTime time = LocalTime.of(hour, min, sec);
        return LocalDateTime.of(date, time);
    }

    public void loadIcs(String filename) throws FileNotCalendarException {

        try {
            File file = new File(filename);
            Scanner scanner = new Scanner(file);

            String buff;

            //elegxw kathe mia grammh
            buff = scanner.nextLine();
            if (!buff.contains("BEGIN:VCALENDAR") || !filename.endsWith(".ics")) {
                System.err.println("File is not a calendar or corrupted.");
                throw new FileNotCalendarException();
            }

            //loop mexri na breis vevent h vtask

            //termatismos sto end vcalendar

            buff = scanner.nextLine();
            while (!buff.contains("END:VCALENDAR")) { //dld telos arxeiou
                String token;
                LocalDateTime dt;
                if (buff.contains("BEGIN:VEVENT")) {
                    //pianei periptwseis aplou event kai appointment
                    boolean isAppointment = false;//arxikopoihsh
                    Appointment app = new Appointment();
                    Event ev = new Event();
//                         FORMAT
//                        "BEGIN:VEVENT\n" +
//                        "UID:" + this.getUid() + "\n" +
//                        "CREATED:" + this.DTtoIcs(this.getDateTime()) + "\n" +
//                        "DTSTART:" + this.DTtoIcs(this.getStartDt()) + "\n" +
//                        "DURATION:" + this.durationToIcal(this.getDuration()) + "\n" +
//                        "SUMMARY:" + this.getTitle() + "\n"+
//                        "DESCRIPTION:" + this.getDescription() + "\n"+
//                        "END:VEVENT"
                    //an petyxw idiothtes apokleistikes sto appointment ekxwrw true sto isappointment
                    //kanw alages se setes kai se event kai se appointment alla apofasizw to antikeimeno pou tha mpei sto calendar sto telos me bash to isappointment
                    while (!buff.contains("END:VEVENT")) {
                        if (buff.contains("UID:")) {
                            token = buff.substring(4); //xwrizw to string sto shmeio pou exw to data pou thelw
                            app.setUid(UUID.fromString(token)); //pernaw to etoimo token ston set
                            ev.setUid(UUID.fromString(token));

                        } else if (buff.contains("CREATED:")) {
                            token = buff.substring(8); //epeidh einai typu datetime apo string prepei na kanw metatrophs
                            app.setDateTime(this.icsToLDT(token));
                            ev.setDateTime(this.icsToLDT(token));

                        } else if (buff.contains("DTSTART:")) {
                            token = buff.substring(8);
                            app.setStartDt(this.icsToLDT(token));
                            isAppointment = true;

                        } else if (buff.contains("DURATION:")) {
                            token = buff.substring(9);
                            app.setDuration(this.icsDurToLDT(token));
                            isAppointment = true;

                        } else if (buff.contains("SUMMARY:")) {
                            token = buff.substring(8);
                            app.setTitle(token);
                            ev.setTitle(token);

                        } else if (buff.contains("DESCRIPTION:")) {
                            token = buff.substring(12);
                            app.setDescription(token);
                            ev.setDescription(token);

                        }
                        buff = scanner.nextLine();
                    }

                    if (isAppointment == true) {
                        this.addEvent(app);
                    } else {
                        this.addEvent(ev);
                    }


                } else if (buff.contains("BEGIN:VTODO")) {
                    Task task = new Task();
//                "BEGIN:VTODO\n" +
//                "UID:" + this.getUid() + "\n" +
//                "CREATED:" + this.DTtoIcs(this.getDateTime()) + "\n" +
//                "DUE:" + this.DTtoIcs(this.getDeadline()) + "\n" +
//                "SUMMARY:" + this.getTitle() + "\n"+
//                "DESCRIPTION:" + this.getDescription() + "\n"+
//                "END:VTODO"
                    while (!buff.contains("END:VTODO")) {
                        if (buff.contains("UID:")) {
                            token = buff.substring(4); //xwrizw to string sto shmeio pou exw to data pou thelw
                            task.setUid(UUID.fromString(token)); //pernaw to etoimo token ston set
                        } else if (buff.contains("CREATED:")) {
                            token = buff.substring(8); //epeidh einai typu datetime apo string prepei na kanw metatrophs
                            task.setDateTime(this.icsToLDT(token));
                        } else if (buff.contains("DUE:")) {
                            token = buff.substring(4);
                            task.setDeadline(this.icsToLDT(token));
                        } else if (buff.contains("SUMMARY:")) {
                            token = buff.substring(8);
                            task.setTitle(token);
                        } else if (buff.contains("DESCRIPTION:")) {
                            token = buff.substring(12);
                            task.setDescription(token);
                        }
                        buff = scanner.nextLine();
                    }
                    this.addEvent(task);
                }
                buff = scanner.nextLine();
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.err.println("Error finding/loading file " + filename);
        }
        path= filename;
    }

    public void sort(){
        try {
            this.events.sort(new EventComparator()); //se aujousa seira analoga ta dt opws dhlwthike sthn event comparator
        }catch(NullPointerException e){
            System.err.println("Error sorting calendar/arraylist.");
        }
    }

    public int indexOfEvent(Event e){
        return events.indexOf(e);
    }

    public Event getEvent(int index){
        return events.get(index);
    }

    public Event setEvent(int index, Event e){
        return events.set(index, e);
    }

    public void replace(Event old, Event e){
        setEvent(indexOfEvent(old), e);
    }
}


//gia to sorting, orizw enan comparator
class EventComparator implements Comparator<Event> {

    @Override
    public int compare(Event e1, Event e2) {
        if (e1.getDateTime().isEqual(e2.getDateTime())){
            return 0;
        }else if(e1.getDateTime().isAfter(e2.getDateTime())){
            return 1;
        }else{
            return -1;
        }
    }
}

class FileNotCalendarException extends Exception{
    FileNotCalendarException(){}
}

class CalendarSaveFailureException extends Exception{
    CalendarSaveFailureException(){}
}