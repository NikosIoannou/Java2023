package org.example;
//h main klash

public class Main {
    public static void main(String[] args){
        /*Implementation se commandline
         *IOManager manager= new IOManager(new Console(args));
         * manager.managerMain();
         */
        IOManager manager= new IOManager(new Graphical(720,580, "Calendar"));
        manager.managerMain();
    }
}


