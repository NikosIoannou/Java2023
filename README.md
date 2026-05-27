## Συμμετέχοντες it2022023, it2022141, it2022119

### Μπαίνουμε στον φάκελο oop2023
    cd ./oop2023/
### Αν θέλουμε να διαγράψουμε προηγούμενα builds, κάνουμε clean
    mvn clean
### Χτίζουμε package
    mvn package
### Εκτελούμε το αρχείο jar που έχει χτιστεί στον target  μαζί με τα ανάλογα arguements που έχουν δωθεί από την εκφώνηση
    java -jar ./target/calendar.jar day calendar1.ics