package org.example;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.UUID;

public class IOManager {
    private Console console;
    private Graphical graphical;
    private boolean isConsole;
    private boolean isGraphical;
    public static final int CONSOLE=0;
    public static final int GRAPHICAL=1;

    //default
    public IOManager() {}

    public IOManager(Console manager){
        isConsole=true;
        isGraphical=false;
        this.console=(Console)manager;
    }

    public IOManager(Graphical manager){
        isConsole=false;
        isGraphical=true;
        this.graphical=(Graphical)manager;
    }
    public void managerMain(){
        if (isConsole){
            console.consoleMain();
        }else{
            graphical.graphicalMain();
        }
    }

}

class Console extends IOManager{
    public Console(String[] args){
        super();
        this.args=args;
    }

    //klash pou diaxeirizetai mynhmata pros ton xrhsth kai leitourgies input output
    //static giati de xreiazomaste parapanw apo mia instances ths klashs kai twn leitourgiwn ths sto programma
    private int printMode; //pws tha ektypwthei h lista gegonotwn
    private String fileName;
    private int operationMode; //(1) emfanizei dedomena gegonotwn, (2) enhmerwnei hmerologio me kainourgia dedomena
    private String[] args;

    public boolean isConsole(){
        return true;
    }

    public void consoleMain(){
        passArgs(args); //metaferei sth klash ta arguements apto comandline
        //kanoume construct to calendar
        Calendar calendar = new Calendar();
        //load to calendar
        try {
            calendar.loadIcs(getFileName());
        }catch (FileNotCalendarException e){
            System.out.println("File is not a calendar!");
        }
        //sortaroume ta events meta to load
        calendar.sort();
        //Το πρόγραμμα έχει 2 βασικές λειτουργίες:
        if (getOperationMode() == 1) {         //1. Να εμφανίσει δεδομένα γεγονότων.
            printEventData(calendar);
        } else if (getOperationMode() == 2) {   //2. Να ενημερώσει ένα ημερολόγιο με καινούργια γεγονότα
            //emfanizoume ta amesa ekremws appointments kai tasks
            notifyEvents(calendar);
            updateCalendarWithNewData(calendar);
        }
        try {
            calendar.saveIcs();
        }catch (CalendarSaveFailureException e){
            System.err.println("Calendar save failed!");
        }
    }

    public int getOperationMode(){
        return operationMode;
    }

    public String getFileName() {
        return fileName;
    }

    public void passArgs(String[] args){
        if (args.length==1){ // onoma arxeiou calendar
            operationMode=2; //update dedomena
            fileName = args[0]; //onoma arxeiou ical
        }else if (args.length==2){ //onoma executable, mode kai arxeio
            operationMode=1; //print kai updaate dedomena
            String modeName = args[0]; //me poio mode leitourgei to programma
            fileName = args[1]; //onoma arxeiou ical
            //pio efficient apo if
            switch (modeName) {
                case "day":
                    printMode = 1;
                    break;
                case "week":
                    printMode = 2;
                    break;
                case "month":
                    printMode = 3;
                    break;
                case "pastday":
                    printMode = 4;
                    break;
                case "pastweek":
                    printMode = 5;
                    break;
                case "pastmonth":
                    printMode = 6;
                    break;
                case "todo":
                    printMode = 7;
                    break;
                case "due":
                    printMode = 8;
                    break;
                default:
                    System.err.println("Invalid arguements!");
                    System.exit(1);
            }
        }else{
            System.err.println("Invalid arguements!");
            System.exit(1);
        }

    }

    public void printEventData(Calendar calendar) {
        try {
            switch (printMode) {
                case 1:
                    printDay(calendar);
                    break;
                case 2:
                    printWeek(calendar);
                    break;
                case 3:
                    printMonth(calendar);
                    break;
                case 4:
                    printPastDay(calendar);
                    break;
                case 5:
                    printPastWeek(calendar);
                    break;
                case 6:
                    printPastMonth(calendar);
                    break;
                case 7:
                    printToDo(calendar);
                    break;
                case 8:
                    printDue(calendar);
                    break;
            }
        }catch (NullPointerException e){
            System.err.println("Calendar is empty");
        }

    }

    public void updateCalendarWithNewData(Calendar calendar) {
        //loop while
        Scanner scanner = new Scanner(System.in);
        String input;

        //thelete na prosthesete gegonota
        System.out.println("Θέλετε να προσθέσετε γεγονός; (Y/N)");
        input= scanner.nextLine();

        if (input.equals("Y")){
            addEvent(calendar);
        }

        //Να αλλάξει τα στοιχεία ενός υπάρχοντος γεγονότος ανάλογα με το είδος του γεγονότος.
        System.out.println("Θέλετε να αλλάξετε τα στοιχεία κάποιου υπάρχοντος γεγονότος; (Y/N)");
        input= scanner.nextLine();

        if (input.equals("Y")){
            updateEvent(calendar);
        }

        //Να αλλάξει την κατάσταση μιας εργασίας.
        System.out.println("Θέλετε να αλλάξετε τη κατάσταση κάποιας εργασίας; (Y/N)");
        input= scanner.nextLine();

        if (input.equals("Y")){
            changeState(calendar);
        }

        //telos tou update exoume save
        try {
            calendar.saveIcs();
        }catch (CalendarSaveFailureException e){
            System.err.println("Failure saving calendar!");
        }
    }

    private void addEvent(Calendar calendar){
        String input;
        Scanner scanner = new Scanner(System.in);
        //boolean gia na kanw repeat menu prompts kai na janaparw input an h apanthsh den htan egkyrh
        boolean repeat;
        //app h task
        do {
            System.out.println("Επιλέξτε τον τύπο γεγονότος που θέλετε να προσθέσετε \n" +
                    "(1) Ραντεβού \n" +
                    "(2) Εργασία \n" +
                    "(3) Απλό γεγονός \n");
            input = scanner.nextLine();
        }while (!input.equals("1") && !input.equals("2") && !input.equals("3"));
        //orizw geniko event
        //analoga thn epilogh tou xrhsth xrhsimopoiw ton analogo constructor gia to event
        Event event;
        if (input.equals("1")){
            event = new Appointment();
        }else if (input.equals("2")){
            event = new Task();
        }else{
            event = new Event();
        }
        event.setUid(UUID.randomUUID());
        //hmeromhnia
        do {
            try {
                repeat=false; //reset
                System.out.println("Δώστε ημερομηνία για το γεγονός: (yyyy/mm/dd/hh/mm)");
                System.out.println("Year: ");
                int year = Integer.parseInt(scanner.nextLine());
                System.out.println("Month: ");
                int month = Integer.parseInt(scanner.nextLine());
                System.out.println("Day: ");
                int day = Integer.parseInt(scanner.nextLine());
                System.out.println("Hour: ");
                int hour = Integer.parseInt(scanner.nextLine());
                System.out.println("Minute: ");
                int min = Integer.parseInt(scanner.nextLine());
                LocalDateTime datetime= LocalDateTime.of(year, month, day, hour, min);
                event.setDateTime(datetime);
                //an ola phgan kala den kanoume loop
            }catch (DateTimeException e){
                System.err.println("Invalid datetime values.");
                repeat=true;
                //epanalabe to loop kai ksanazhta times mexri na labeis egkyres
            }
        }while (repeat==true);
        //titlos
        System.out.println("Δώστε έναν τίτλο για το γεγονός");
        input= scanner.nextLine();
        event.setTitle(input);
        //description gegonotos
        System.out.println("Δώστε μία περιγραφή για το γεγονός : ");
        input= scanner.nextLine();
        event.setDescription(input);
//      • Ένα ραντεβού είναι ένα γεγονός που έχει συγκεκριμένη ημερομηνία και ώρα έναρξης και συγκεκριμένη διάρκεια.
        if (event instanceof Appointment){
            //typecast gia diaxeirish ws appointment
            Appointment appointment= (Appointment)event;
            //かざき
            //dt enarjhs
            do {
                try {
                    repeat=false; //reset
                    System.out.println("Δώστε ημερομηνία και ώρα έναρξης για το γεγονός: (yyyy/mm/dd/hh/mm)");
                    System.out.println("Year: ");
                    int year = Integer.parseInt(scanner.nextLine());
                    System.out.println("Month: ");
                    int month = Integer.parseInt(scanner.nextLine());
                    System.out.println("Day: ");
                    int day = Integer.parseInt(scanner.nextLine());
                    System.out.println("Hour: ");
                    int hour = Integer.parseInt(scanner.nextLine());
                    System.out.println("Minute: ");
                    int min = Integer.parseInt(scanner.nextLine());
                    LocalDateTime startDt= LocalDateTime.of(year, month, day, hour, min);
                    appointment.setStartDt(startDt);
                }catch (DateTimeException e){
                    System.err.println("Invalid datetime values.");
                    repeat=true;
                }
            }while (repeat);
            //diarkeia
            do {
                try {
                    repeat=false; //reset
                    System.out.println("Δώστε μία διάρκεια για το ραντεβού(dd/hh/mm/ss): ");
                    System.out.println("Days: ");
                    int day = Integer.parseInt(scanner.nextLine());
                    System.out.println("Hours: ");
                    int hour = Integer.parseInt(scanner.nextLine());
                    System.out.println("Minutes: ");
                    int min = Integer.parseInt(scanner.nextLine());
                    System.out.println("Seconds: ");
                    int sec = Integer.parseInt(scanner.nextLine());
                    //parse ta data pu mazepsa se morfh ldt
                    LocalDate date = LocalDate.ofYearDay(0, day);
                    LocalTime time = LocalTime.of(hour, min, sec);
                    LocalDateTime duration = LocalDateTime.of(date, time);
                    //set to duration
                    appointment.setDuration(duration);
                }catch (DateTimeException e){
                    System.err.println("Invalid datetime values.");
                    repeat=true;
                }
            }while (repeat==true);
            //add sto calendar
            calendar.addEvent(appointment); //typecast jana gia na to epistrepsw sto calendar ws event
        }else if (event instanceof Task){
//      • Μια εργασία είναι ένα γεγονός που έχει συγκεκριμένη προθεσμία (ημερομηνία και ώρα) που πρέπει να έχει ολοκληρωθεί.
            Task task = (Task)event;
            do {
                try {
                    repeat=false; //reset
                    System.out.println("Δώστε μία προθεσμία για την εργασία: (yyyy/mm/dd/hh/mm)");
                    System.out.println("Year: ");
                    int year = Integer.parseInt(scanner.nextLine());
                    System.out.println("Month: ");
                    int month = Integer.parseInt(scanner.nextLine());
                    System.out.println("Day: ");
                    int day = Integer.parseInt(scanner.nextLine());
                    System.out.println("Hour: ");
                    int hour = Integer.parseInt(scanner.nextLine());
                    System.out.println("Minute: ");
                    int minute = Integer.parseInt(scanner.nextLine());
                    LocalDateTime deadline= LocalDateTime.of(year, month, day, hour, minute);
                    task.setDeadline(deadline);
//                          Κάθε εργασία έχει επίσης και μια κατάσταση ολοκλήρωσης
                    //molis dilothike ara einai uncompleted
                    task.setFinished(false);
                    //add sto calendar
                }catch (DateTimeException e){
                    System.err.println("Invalid datetime values.");
                    repeat=true;
                }
            }while (repeat==true);
            calendar.addEvent(task);
        }else{ //einai aplo event
            calendar.addEvent(event);
        }
    }

    private void updateEvent(Calendar calendar) {
        String input;
        Scanner scanner = new Scanner(System.in);
        boolean repeat;
        System.out.println("Παραχωρήστε το uid του event για το οποίο θέλετε να αλλάξετε τα στοιχεία: ");
        input=scanner.nextLine();
        //search seiriaka to event sto calendar analoga to uid
        int index=-1;//index tou event pou psaxnoume, arxikopoihsh se -1
        for (Event event: calendar.getEvents()){
            if (event.getUid().toString().equals(input)){ //an to uid pou edwse o xrhsths einai kapoio apta uid twn events sto calendar
                index = calendar.getEvents().indexOf(event);
                break; //brethike ara telos loop
            }
        }
        if (index==-1){
            System.out.println("Δεν υπάρχει γεγονός με το εξής uid");
        }else{
            Event event=calendar.getEvents().get(index); //to event pou vrethike kai theloume na allaksoume
            System.out.println("Θέλετε να αλλάξετε τον τίτλο;(Y/N)");
            input = scanner.nextLine();
            if (input.equals("Y")){
                System.out.println("Δώστε καινούριο τίτλο για το γεγονός");
                input= scanner.nextLine();
                event.setTitle(input);
            }
            System.out.println("Θέλετε να αλλάξετε τη περιγραφή;(Y/N)");
            input = scanner.nextLine();
            if (input.equals("Y")){
                System.out.println("Δώστε καινούρια περιγραφή για το γεγονός");
                input= scanner.nextLine();
                event.setDescription(input);
            }
            System.out.println("Θέλετε να αλλάξετε την ημερομηνία;(Y/N)");
            input = scanner.nextLine();
            if (input.equals("Y")){
                do {
                    try {
                        repeat=false; //reset
                        System.out.println("Δώστε καινούρια ημερομηνία για το γεγονός: (yyyy/mm/dd/hh/mm)");
                        System.out.println("Year: ");
                        int year = Integer.parseInt(scanner.nextLine());
                        System.out.println("Month: ");
                        int month = Integer.parseInt(scanner.nextLine());
                        System.out.println("Day: ");
                        int day = Integer.parseInt(scanner.nextLine());
                        System.out.println("Hour: ");
                        int hour = Integer.parseInt(scanner.nextLine());
                        System.out.println("Minute: ");
                        int min = Integer.parseInt(scanner.nextLine());
                        LocalDateTime datetime= LocalDateTime.of(year, month, day, hour, min);
                        event.setDateTime(datetime);
                    }catch (DateTimeException e){
                        System.err.println("Invalid datetime values.");
                        repeat=true;
                    }
                }while (repeat);
            }
            if (event instanceof Appointment){
                Appointment app=(Appointment)event;
                //dt start
                System.out.println("Θέλετε να αλλάξετε την έναρξη του ραντεβού;(Y/N)");
                input=scanner.nextLine();
                if (input.equals("Y")){
                    do {
                        try {
                            repeat=false; //reset
                            System.out.println("Δώστε νέα ημερομηνία και ώρα έναρξης για το γεγονός: (yyyy/mm/dd/hh/mm)");
                            System.out.println("Year: ");
                            int year = Integer.parseInt(scanner.nextLine());
                            System.out.println("Month: ");
                            int month = Integer.parseInt(scanner.nextLine());
                            System.out.println("Day: ");
                            int day = Integer.parseInt(scanner.nextLine());
                            System.out.println("Hour: ");
                            int hour = Integer.parseInt(scanner.nextLine());
                            System.out.println("Minute: ");
                            int min = Integer.parseInt(scanner.nextLine());
                            LocalDateTime startDt= LocalDateTime.of(year, month, day, hour, min);
                            app.setStartDt(startDt);
                        }catch (DateTimeException e){
                            System.err.println("Invalid datetime values.");
                            repeat=true;
                        }
                    }while (repeat);
                }
                //dur
                System.out.println("Θέλετε να αλλάξετε τη διάρκεια του ραντεβού;(Y/N)");
                input=scanner.nextLine();
                if (input.equals("Y")){
                    do {
                        try {
                            repeat=false; //reset
                            System.out.println("Δώστε νέα διάρκεια για το ραντεβού(dd/hh/mm/ss): ");
                            System.out.println("Days: ");
                            int day = Integer.parseInt(scanner.nextLine());
                            System.out.println("Hours: ");
                            int hour = Integer.parseInt(scanner.nextLine());
                            System.out.println("Minutes: ");
                            int min = Integer.parseInt(scanner.nextLine());
                            System.out.println("Seconds: ");
                            int sec = Integer.parseInt(scanner.nextLine());
                            LocalDate date = LocalDate.ofYearDay(0, day);
                            LocalTime time = LocalTime.of(hour, min, sec);
                            LocalDateTime duration = LocalDateTime.of(date, time);
                            app.setDuration(duration);
                        }catch (DateTimeException e){
                            System.err.println("Invalid datetime values.");
                            repeat=true;
                        }
                    }while (repeat);

                }
                //override tou event sth lista
                ArrayList<Event> evList=calendar.getEvents();
                evList.set(index,app);
                calendar.setEvents(evList);
            }else if (event instanceof Task){
                Task task=(Task)event;
                //deadline
                System.out.println("Θέλετε να αλλάξετε τη προθεσμία της εργασίας;(Y/N)");
                input=scanner.nextLine();
                if(input.equals("Y")){
                    do {
                        try {
                            repeat=false; //reset
                            System.out.println("Δώστε μία προθεσμία για την εργασία: (yyyy/mm/dd/hh/mm)");
                            System.out.println("Year: ");
                            int year = Integer.parseInt(scanner.nextLine());
                            System.out.println("Month: ");
                            int month = Integer.parseInt(scanner.nextLine());
                            System.out.println("Day: ");
                            int day = Integer.parseInt(scanner.nextLine());
                            System.out.println("Hour: ");
                            int hour = Integer.parseInt(scanner.nextLine());
                            System.out.println("Minute: ");
                            int minute = Integer.parseInt(scanner.nextLine());
                            LocalDateTime deadline= LocalDateTime.of(year, month, day, hour, minute);
                            task.setDeadline(deadline);
                            task.setFinished(false);
                        }catch (DateTimeException e){
                            System.err.println("Invalid datetime values.");
                            repeat=true;
                        }
                    }while (repeat);
                }
                ArrayList<Event> evList=calendar.getEvents();
                evList.set(index,task);
                calendar.setEvents(evList);
            }else{
                ArrayList<Event> evList=calendar.getEvents();
                evList.set(index,event);
                calendar.setEvents(evList);
            }
        }
    }

    private void changeState(Calendar calendar) {
        String input;
        Scanner scanner = new Scanner(System.in);
        boolean repeat;
        System.out.println("Παραχωρήστε το uid της εργασίας για την οποία θέλετε να αλλάξετε τη κατάσταση: ");
        input=scanner.nextLine();
        int index=-1;
        for (Event event: calendar.getEvents()){
            if (event.getUid().toString().equals(input) && event instanceof Task){
                index = calendar.getEvents().indexOf(event);
                break;
            }
        }
        if (index==-1){
            System.out.println("Δεν υπάρχει εργασία με το εξής uid");
        }else{
            Task task=(Task)calendar.getEvents().get(index);
            System.out.println("Επιλέξτε κατάσταση για την εργασία \n" +
                    "(1) Ολοκληρωμένη \n" +
                    "(2) Ανολοκλήρωτη");
            input=scanner.nextLine();
            if (input.equals("1")){
                task.setFinished(true);
            }else if (input.equals("2")){
                task.setFinished(false);
            }else{
                System.out.println("Μη έγκυρη απάντηση. Επιλέξτε μεταξύ (1) και (2)");
            }
        }
    }

    //sxetika me events dld kai appointments kai tasks
    //private kathos ta xrhsimopoioume mono entos klashs
    private void printDay(Calendar calendar){ //day για να εκτυπώσει τα γεγονότα μέχρι το τέλος της ημέρας.
        LocalDateTime now = LocalDateTime.now(); //get current time tou xronou arxhs ekteleshs ths methodou wste na exoum ena stathero current
        ArrayList<Event> calevents= calendar.getEvents();
        //calendar get current day
        for (Event event : calevents){
            LocalDateTime edt= event.getDateTime(); //event day time
            //palio condition if:  edt.getYear()==now.getYear() && edt.getDayOfYear()==now.getDayOfYear() && edt.getHour()>=now.getHour() && edt.getMinute()>=now.getMinute()
            if ( (edt.equals(now) || edt.isAfter(now)) && edt.isBefore( now.truncatedTo(ChronoUnit.DAYS).plusDays(1) ) ){ //edt>=now kai edt<telos hmeras, truncated to now einai h arxh ths meras, plusdays 1 einai h arxh ths epomenhs ara before einai telos hmeras
                System.out.println(event); //typwnei analoga me th tostring
            }
        }
    }

    private void printWeek(Calendar calendar){
        //get cur time jana
        LocalDateTime now = LocalDateTime.now();
        ArrayList<Event> calevents= calendar.getEvents();
        for (Event event : calevents){
            LocalDateTime edt= event.getDateTime();
            if ( (edt.equals(now) || edt.isAfter(now)) && edt.isBefore(now.with(DayOfWeek.MONDAY).plusWeeks(1) ) ){ //analogh logikh me truncated se days alla gia weeks
                System.out.println(event);
            }
        }
    }

    private void printMonth(Calendar calendar){
        LocalDateTime now = LocalDateTime.now();
        ArrayList<Event> calevents= calendar.getEvents();
        for (Event event : calevents){
            LocalDateTime edt= event.getDateTime();
            if ( (edt.equals(now) || edt.isAfter(now)) && edt.isBefore( now.withDayOfMonth(1).plusMonths(1) ) ){ //analoga
                System.out.println(event);
            }
        }

    }

    private void printPastDay(Calendar calendar){
        LocalDateTime now = LocalDateTime.now();
        ArrayList<Event> calevents= calendar.getEvents();
        for (Event event : calevents){
            LocalDateTime edt= event.getDateTime();
            if ( edt.isAfter(now.truncatedTo(ChronoUnit.DAYS)) && edt.isBefore(now.truncatedTo(ChronoUnit.DAYS).plusDays(1)) ){ //apo arxh mexri telos ths shmerinhs meras
                System.out.println(event);
            }
        }
        //olhs ths meras anejarthtos current time

    }

    private void printPastWeek(Calendar calendar){
        LocalDateTime now = LocalDateTime.now();
        ArrayList<Event> calevents= calendar.getEvents();
        for (Event event : calevents){
            LocalDateTime edt= event.getDateTime();
            if ( edt.isAfter(now.with(DayOfWeek.MONDAY)) && edt.isBefore(now.with(DayOfWeek.MONDAY).plusWeeks(1)) ){ //theoroume thn deutera arxh ths ebdomadas
                System.out.println(event);
            }
        }
    }

    private void printPastMonth(Calendar calendar){
        LocalDateTime now = LocalDateTime.now();
        ArrayList<Event> calevents= calendar.getEvents();
        for (Event event : calevents){
            LocalDateTime edt= event.getDateTime();
            if ( edt.isAfter(now.withDayOfMonth(1)) && edt.isBefore(now.withDayOfMonth(1).plusMonths(1)) ){ //prwth mera mhna mexri prwth epomenh mhna
                System.out.println(event);
            }
        }
    }

    //sxetika me tasks mono
    private void printToDo(Calendar calendar){
        //bool completed false due true
        //completed false dld
        ArrayList<Task> tasks = getTaskListFromCalendar(calendar);
        LocalDateTime now = LocalDateTime.now();
        for (Task task : tasks){
            if ( !task.isFinished() && task.getDeadline().isAfter(now)){
                System.out.println(task);
            }
        }

    }

    private void printDue(Calendar calendar){
        //bool comleted true due true
        ArrayList<Task> tasks = getTaskListFromCalendar(calendar);
        LocalDateTime now = LocalDateTime.now();
        for (Task task : tasks){
            if ( task.isFinished() && task.getDeadline().isAfter(now)){
                System.out.println(task);
            }
        }


    }

    private ArrayList<Task> getTaskListFromCalendar(Calendar calendar){
        ArrayList<Event> calevents = calendar.getEvents();
        ArrayList<Task> tasks= new ArrayList<>(0); //kenh lista
        for (Event event : calevents){
            if (event instanceof Task){
                tasks.add( (Task) event);
            }
        }
        return tasks;
    }

    public void notifyEvents(Calendar calendar){
        try {
            LocalDateTime now = LocalDateTime.now();
            boolean gotApp = false, gotTask = false;
            //ta events einai hdh sorted
            //typwnoume to prwto appointment kai prwto task pou einai amesws meta to current date time k meta spame to loop
            for (Event event : calendar.getEvents()) {
                if (gotApp && gotTask) {
                    break;
                } else {
                    if (event instanceof Appointment) {
                        Appointment app = (Appointment) event;
                        if (app.getStartDt().isAfter(now) && !gotApp) { //!gotApp dld den exoume typwsei hdh ena appointment
                            System.out.println("Αμέσως επόμενο ραντεβού: ");
                            System.out.println(app);
                            gotApp = true;
                        }
                    } else if (event instanceof Task) {
                        Task task = (Task) event;
                        if (task.getDeadline().isAfter(now) && !gotTask) { //analogws me !gotTask
                            System.out.println("Αμέσως επόμενη εργασία: ");
                            System.out.println(task);
                            gotTask = true;
                        }
                    }
                }
            }
        }catch (NullPointerException e){
            System.err.println("Error accessing events");
        }
    }

    //unused
    public boolean confirmContinue() {
        boolean exit=false;
        System.out.println("Έξοδος από πρόγραμμα; (Y/N)");
        Scanner sc= new Scanner(System.in);
        if (sc.nextLine().equals("Y")){
            exit=true;
        }
        return exit;
    }

}
