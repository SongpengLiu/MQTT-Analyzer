package org.example;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Log {
    static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    static StringBuffer log = new StringBuffer();
    static private int level =0;
    static final long LOG_BUFFER_SIZE = 10000;
    static final String LOG_FILE_NAME = "log.txt";
    static public void setLogLevel(int inputLevel){
        level = inputLevel;
    }

    public static void printLog(String inputLog, int inputLevel) {
        if(inputLevel> level){
            return;
        }

        System.out.println("[" + LocalDateTime.now().format(formatter) + "]: " + inputLog);
        log.append("[" + LocalDateTime.now().format(formatter) + "]: " + inputLog+"\r\n");
        if (log.length() > LOG_BUFFER_SIZE) {
            writeLogToFile();
            log = new StringBuffer();
        }
    }

    public static void writeLogToFile() {
        try {
            BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(LOG_FILE_NAME, true));
            bufferedWriter.write(log.toString());
            bufferedWriter.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public static void clearLog(){
        log = new StringBuffer();
    }
}