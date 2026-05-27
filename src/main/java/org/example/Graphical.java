package org.example;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.filechooser.FileNameExtensionFilter;
import static javax.swing.JOptionPane.*;
import java.time.*;
import gr.hua.dit.oop2.calendar.*;

import java.io.*;
import java.time.LocalDateTime;
import java.time.chrono.ChronoLocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.UUID;

class Graphical extends IOManager {

    private int width, height;
    private String title;
    private JFrame frame; //mainframe
    private JFrame editFrame;
    private JPanel calendarPanel, infoPanel, optionsPanel, titlePanel, descriptionPanel, editPanel, savePanel;
    private JLabel titleLabel, descriptionLabel, startupLabel;
    private JScrollPane calendarPane, infoPane, descriptionPane;
    private Calendar calendar;
    private boolean noCalendarLoaded;
    private int eventCount, appCount, taskCount; //for naming new events
    private Event selectedEvent; //while editing
    private JButton selectedEventButton;
    private ArrayList<Event> notified;

    public Graphical(int width, int height, String title) {
        super();
        this.width=width;
        this.height=height;
        this.title=title;
        this.noCalendarLoaded=true;
        calendar=new Calendar();
        eventCount=0;
        appCount=0;
        taskCount=0;
        notified= new ArrayList<Event>();
    }
    //initframes
    //adsepanel
    //setlayout
    public void graphicalMain() {
        graphicalInit(width, height, title);
        layoutInit();
        calendarInit();
        infoInit();
        optionsInit();
        TimeTeller teller = TimeService.getTeller();
        teller.addTimeListener(this::notifyUser);
    }
    public void notifyUser(TimeEvent e){
        if (noCalendarLoaded){
            return;
        }
        LocalDateTime now = e.getDateTime();
        LocalDateTime aWeek = now.plusWeeks(1);
        boolean finished= false;
        for (Event event: calendar.getEvents()){
            if (finished){
                return;
            }
            try{
                if (notified.contains(event)){
                    return;
                }
            }catch(NullPointerException ignored){}
            if (event instanceof Appointment &&
            ((Appointment)event).getStartDt()
            .isAfter(now) && ((Appointment)event)
            .getStartDt().isBefore(aWeek)){
                showMessageDialog(frame, toStringGui(((Appointment)event).toString()),
                                  "Next Appointment", INFORMATION_MESSAGE);
                notified.add(event);
                finished=true;
            }else if (event instanceof Task &&
            ((Task)event).getDeadline().isAfter(now) &&
            ((Task)event).getDeadline().isBefore(aWeek)){
                showMessageDialog(frame, toStringGui(((Task)event).toString()),
                                  "Next Task", INFORMATION_MESSAGE);
                notified.add(event);
                finished=true;
            }
        }
    }

    private void graphicalInit(int width, int height, String title) {
        frame = new JFrame(title);
        frame.setSize(width, height);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocation(getScreenCentre(frame));
        frame.setResizable(false);
        frame.setVisible(true);
    }

    private void layoutInit(){
        frame.setLayout(new BorderLayout(5,5));
        calendarPanel= new JPanel();
        calendarPanel.setLayout(new BoxLayout(calendarPanel, BoxLayout.Y_AXIS));
        calendarPanel.setPreferredSize(new Dimension(frame.getWidth()*3/8-20, frame.getHeight()));
        calendarPane=new JScrollPane(calendarPanel);

        infoPanel= new JPanel(new BorderLayout());
        infoPanel.setPreferredSize(new Dimension(frame.getWidth()*5/8, frame.getHeight()*3/4));

        optionsPanel= new JPanel(new FlowLayout());
        optionsPanel.setPreferredSize(new Dimension(frame.getWidth(), 40));

        frame.add(calendarPane, BorderLayout.WEST);
        frame.add(infoPanel, BorderLayout.EAST);
        frame.add(optionsPanel, BorderLayout.SOUTH);
    }

    private void optionsInit(){

        addButton("Load calendar", l->loadCalendar(), optionsPanel);
        addButton("Save calendar", l->saveCalendar(), optionsPanel);
        addButton("Add event", l->addGeneralEvent(), optionsPanel);
        addButton("Edit", l->editEvent(), optionsPanel);
    }

    private void calendarInit(){
        startupLabel=addLabel("Load a calendar to view events", calendarPanel);
    }

    private void infoInit(){

        titlePanel=new JPanel(new FlowLayout());
        titleLabel = new JLabel("Event title");
        titlePanel.setPreferredSize(new Dimension(infoPanel.getWidth(), 36));
        titlePanel.add(titleLabel);
        infoPanel.add(titlePanel, BorderLayout.NORTH);

        descriptionPanel=new JPanel();
        descriptionPanel.setLayout(new BoxLayout(descriptionPanel, BoxLayout.Y_AXIS));
        descriptionLabel = new JLabel("Event info");
        descriptionPanel.setPreferredSize(new Dimension(infoPanel.getWidth(), infoPanel.getHeight()-36));
        descriptionPanel.add(descriptionLabel);
        descriptionPane=new JScrollPane(descriptionPanel);
        infoPanel.add(descriptionPane, BorderLayout.SOUTH);
    }

    private JButton addButton(String text, ActionListener l, JPanel panel){
        JButton button = new JButton(text);
        button.addActionListener(l);
        panel.add(button);
        frame.setVisible(true);
        return button;
    }

    private JLabel addLabel(String text, JPanel panel){
        JLabel label = new JLabel(text);
        panel.add(label);
        frame.setVisible(true);
        return label;
    }

    private JTextField addTextField(String text, JPanel panel){
        JTextField textField= new JTextField(text);
        panel.add(textField);
        return textField;
    }

    private void loadCalendar(){
        calendar= new Calendar();
        try {
            calendar.loadIcs(chooseFile());
            calendar.sort();
            noCalendarLoaded=false;
            //refresh panel
            calendarPanel.removeAll();
            calendarPane.repaint();
            //add events sto panel
            for (Event event : calendar.getEvents()){
                addButton(event.getTitle(), l->showEvent(event), calendarPanel);
            }
        }catch (NoSuchElementException | FileNotCalendarException e){
            showMessageDialog(null,"No calendar loaded.", "Error!", ERROR_MESSAGE);
        }
    }

    private void saveCalendar(){
        try {
            //enter path
            calendar.setPath(fileDestination());
            calendar.saveIcs();
            showMessageDialog(null,"Calendar saved!", "Success!", WARNING_MESSAGE);
        }catch (CalendarSaveFailureException | NullPointerException e){
            showMessageDialog(null,"Couldn't save calendar", "Failure!", ERROR_MESSAGE);
        }
    }

    private String chooseFile() throws FileNotCalendarException {
        JFileChooser fileChooser = new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter("ICS Files", "ics");
        fileChooser.setFileFilter(filter);
        int result = fileChooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            return fileChooser.getSelectedFile().getAbsolutePath();
        } else {
            throw new FileNotCalendarException();
        }
    }
    private String fileDestination(){
        JFileChooser fileChooser= new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter("ICS Files", "ics");
        fileChooser.setFileFilter(filter);
        int result = fileChooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            return fileChooser.getSelectedFile().getAbsolutePath();
        }else{
            return null;
        }
    }

    private void editEvent() {
        try{
            selectedEvent.getUid();//prokalei null pointer exception an den exoume epileksei event
            editInit();
            editEventAttributes();
        }catch (NullPointerException e){
            showMessageDialog(null, "No event selected", "Error!", ERROR_MESSAGE);
        }
    }

    private void editInit() {
        //frame
        editFrame= new JFrame("Edit");
        editFrame.setLayout(new BorderLayout());
        editFrame.setSize(infoPanel.getSize());
        editFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        editFrame.setLocation(getScreenCentre(editFrame));
        editFrame.setAlwaysOnTop(true);
        editFrame.setResizable(false);
        editFrame.setVisible(true);
        //optionpanel
        savePanel= new JPanel(new FlowLayout());
        savePanel.setPreferredSize(new Dimension(editFrame.getWidth(), 40));
        editFrame.add(savePanel, BorderLayout.SOUTH);
    }

    private void editEventAttributes(){
        Event e= selectedEvent;
        JTextField[] textFields= new JTextField[5];
        editPanel= new JPanel(new GridLayout(5,2));
        editFrame.add(editPanel);
        addLabel("Title: ", editPanel);
        textFields[0]= addTextField(e.getTitle(), editPanel);
        addLabel("Description: ", editPanel);
        textFields[1]= addTextField(e.getDescription(), editPanel);
        addLabel("Datetime: ", editPanel);
        textFields[2]= addTextField(e.getDateTime().toString(), editPanel);
        if (selectedEvent instanceof Appointment){
            Appointment a= (Appointment) selectedEvent;
            addLabel("Start datetime: ", editPanel);
            textFields[3]= addTextField(a.getStartDt().toString(), editPanel);
            addLabel("Duration: ", editPanel);
            textFields[4]= addTextField(a.getDuration().toString(), editPanel);
        }else if (selectedEvent instanceof Task){
            Task t= (Task) selectedEvent;
            addLabel("Deadline: ", editPanel);
            textFields[3]= addTextField(t.getDeadline().toString(), editPanel);
            addLabel("Finished: ", editPanel);
            textFields[4]= addTextField(Boolean.toString(t.isFinished()), editPanel);
        }
        JButton saveButton = addButton("Save changes", l->saveChanges(textFields), savePanel);
        JButton removeButton = addButton("Remove event", l->removeEvent(), savePanel);
    }

    private void saveChanges(JTextField[] textFields){
        Event e= selectedEvent;
        e.setTitle(textFields[0].getText());
        e.setDescription(textFields[1].getText());
        try {
            e.setDateTime(toLdt(textFields[2].getText()));
            if (e instanceof Appointment) {
                ((Appointment) e).setStartDt(toLdt(textFields[3].getText()));
                ((Appointment) e).setDuration(toLdt(textFields[4].getText()));
            } else if (e instanceof Task) {
                ((Task) e).setDeadline(toLdt(textFields[3].getText()));
                ((Task) e).setFinished(Boolean.getBoolean(textFields[4].getText()));
            }
        }catch (DateTimeParseException exception){
            showMessageDialog(editFrame, "Provide datetime values as yyyy-mm-ddThh:mm");
        }
        showEvent(e);
        calendar.replace(selectedEvent, e);
        showMessageDialog(editFrame, "Changes saved!", "Success!", INFORMATION_MESSAGE);
        frame.repaint();
    }

    private LocalDateTime toLdt(String string){
        return LocalDateTime.parse(string);
    }

    private void addGeneralEvent(){
        int choice;
        //Custom button text
        Object[] options = {"Appointment",
                            "Task",
                            "Cancel"};
        choice= showOptionDialog(frame,
                                "What type",
                                "Select event type",
                                YES_NO_CANCEL_OPTION,
                                QUESTION_MESSAGE,
                                null,
                                options,
                                options[2]);
        switch (choice){
            case 0:
                addAppointment();
                break;
            case 1:
                addTask();
                break;
        }
        refreshCalendar();
    }

    private void refreshCalendar() {
        calendarPanel.removeAll();

        calendar.sort();
        for (Event event: calendar.getEvents()){
            addButton(event.getTitle(), l->showEvent(event), calendarPanel);
        }
        calendarPanel.repaint();
        calendarPane.repaint();
    }

    private void addEvent() {
        Event event=new Event();
        eventCount++;
        event.setTitle("New event"+" "+eventCount);
        event.setUid(UUID.randomUUID());
        calendar.addEvent(event);
        addButton(event.getTitle(), l->showEvent(event), calendarPanel);
    }

    private void removeEvent(){
        calendar.removeEvent(selectedEvent);
        refreshCalendar();
    }

    private void addAppointment() {
        Appointment event=new Appointment();
        appCount++;
        event.setTitle("New appointment"+" "+appCount);
        event.setUid(UUID.randomUUID());
        calendar.addEvent(event);
        addButton(event.getTitle(), l->showEvent(event), calendarPanel);
    }

    private void addTask() {
        Task event=new Task();
        taskCount++;
        event.setTitle("New task"+" "+taskCount);
        event.setUid(UUID.randomUUID());
        calendar.addEvent(event);
        //calendarPane.repaint();
        addButton(event.getTitle(), l->showEvent(event), calendarPanel);
    }

    private void showEvent(Event e){
        descriptionPanel.removeAll();
        descriptionPane.repaint();
        descriptionLabel = new JLabel(toStringGui(e.toString()));
        descriptionPanel.add(descriptionLabel);
        titlePanel.removeAll();
        titlePanel.repaint();
        titleLabel= new JLabel(e.getTitle());
        titlePanel.add(titleLabel);
        frame.setVisible(true);
        selectedEvent=e;
    }

    //gia themata me to newline, printaroume to string se morfh html
    public String toStringGui(String string){
        String ret;
        ret="<html>" + string.replaceAll("<","&lt;")
                             .replaceAll(">", "&gt;")
                             .replaceAll("\n", "<br/>") + "</html>";
        return ret;
    }

    public Point getScreenCentre(Frame frame) {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        return new Point((screenSize.width - frame.getWidth()) / 2, (screenSize.height - frame.getHeight()) / 2);
    }

}
