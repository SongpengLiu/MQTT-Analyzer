package org.example;


import org.eclipse.paho.client.mqttv3.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

import static java.lang.Thread.sleep;

/**
 * Hello world!
 */
public class App {
    static String broker = null;
    static int instanceCount = 0;
    static int qos = 0;
    static int delay = 0;
    static int localQos = 0;
    static List<Analyzer> analyzers = new ArrayList<>();
    static int DURATION =60;
    static MqttSession mqttSession;
    static int state =0;
    static LocalDateTime roundStart;

    static long totalCount =0;
    static long totalLost =0;
    static long totalMiss=0;
    static long totalInstance=0;
    static long totalRound =0;
    static long totalResponseTime =0;
    static long totalDropped =0;
    static long totalAverageDelay=0;
    static long totalSysInfo=0;
    static boolean oneTimeFlag =false;
    static final boolean ONE_TIME_TEST = false;


    public static void main(String[] args) {
        if(args.length==1){
            broker = args[0]; //get broker address;
        }
        else {
            return;
        }
        Log.setLogLevel(1); // set log level

        mqttSession= new MqttSession(broker,"u7669411Analyzer");
        mqttSession.connect();
        mqttSession.setListener();
        mqttSession.subscribe("counter/#",localQos);
//        mqttSession.subscribe("$SYS/#",0);


        if(ONE_TIME_TEST) {
            Log.printLog("one time test ",1);
            instanceCount = 10;
            delay = 0;
            DURATION = 10;
            qos = 0;
            localQos = 0;
            oneTimeTest();
        }
        else{
            Log.printLog("Iteration test",1);
            testLoop();
        }
    }
     static public void testLoop(){
        if(!mqttSession.isConnected()){
            mqttSession.reConnect();
        }

        Log.printLog("new round: "+analyzers.size(),2);
        if(instanceCount<5){
            instanceCount++;
        }
        else if(delay<4){
            delay ++;
            instanceCount =1;
        }
        else if(qos <2){
            qos++;
            delay=0;
            instanceCount=1;
        }
        else if(localQos<2){
            localQos++;
            qos =0;
            delay=0;
            instanceCount=1;
        }
        else{ //finished all tests
            finalAnalyze();
            mqttSession.disConnect();
            Log.writeLogToFile();
            Log.clearLog();
            System.exit(0);
        }

        for(int i =0;i <instanceCount; i++){
            analyzers.add(new Analyzer(instanceCount, delay, qos, localQos,DURATION));
        }

        mqttSession.sendMessage("request/qos",String.valueOf(qos),0);
        mqttSession.sendMessage("request/delay", String.valueOf(delay),0);
        mqttSession.sendMessage("request/instancecount",String.valueOf(instanceCount),0);
        mqttSession.sendMessage("request/duration",String.valueOf(DURATION),0);
        roundStart = LocalDateTime.now();
        Log.printLog("message sent: counter/"+instanceCount+"/"+qos+"/"+delay +" Duration: "+DURATION,1);

        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                finishRound();
            }
        };
        Timer timer =new Timer();
        timer.schedule(timerTask, (DURATION + 5) * 1000);
    }
    static void oneTimeTest(){

        if(oneTimeFlag == true){ //finished all tests
            finalAnalyze();
            Log.writeLogToFile();
            Log.clearLog();
            System.exit(0);
        }

        oneTimeFlag =true;

        for(int i =0;i <instanceCount; i++){
            analyzers.add(new Analyzer(instanceCount, delay, qos, localQos,DURATION));
        }

        mqttSession.sendMessage("request/qos",String.valueOf(qos),0);
        mqttSession.sendMessage("request/delay", String.valueOf(delay),0);
        mqttSession.sendMessage("request/instancecount",String.valueOf(instanceCount),0);
        mqttSession.sendMessage("request/duration",String.valueOf(DURATION),0);
        roundStart = LocalDateTime.now();
        Log.printLog("message sent: counter/"+instanceCount+"/"+qos+"/"+delay +" Duration: "+DURATION,1);

        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                finishRound();
            }
        };
        Timer timer =new Timer();
        timer.schedule(timerTask, (DURATION + 5) * 1000);
    }

    static void finishRound(){
        for(int i=1;i<=instanceCount;i++){
            Analyzer analyzer =analyzers.get(analyzers.size()-1-instanceCount+i);
            analyzer.averageDelay= analyzer.averageDelay/ (analyzer.getSize()-1);
            Log.printLog(analyzer.toString(),0);
            totalCount = totalCount+analyzer.getSize();
            totalLost = totalLost+analyzer.getLost();
            totalMiss =totalMiss+analyzer.getMissOrder();
            totalResponseTime =totalResponseTime+analyzer.responseTime;
            totalInstance++;
            totalAverageDelay =totalAverageDelay + analyzer.averageDelay;
        }
        Log.printLog("Finished receiving, total count: "+totalCount, 1);
        totalRound++;
        Log.printLog("totalCount: "+totalCount
                +", totalMiss: "+totalMiss
                +", totalLost: "+totalLost
                +", totalResponseTime: "+totalResponseTime
                +", totalInstance: "+totalInstance
                +", totalRound: "+totalRound
                +", totalDropped: "+totalDropped
                +", totalAverageDelay: "+totalAverageDelay
                +", totalSysInfo: "+totalSysInfo,1);
        Log.writeLogToFile();
        Log.clearLog();
        if(ONE_TIME_TEST) {
            oneTimeTest();
        }
        else{
            testLoop();
        }
    }
    static void messageAnalyze(String topic, MqttMessage message){
        if(topic.contains("SYS")){
            totalSysInfo++;
        }

        if(topic.contains("counter")){
            if(message.toString().contains("finished")){
                Log.printLog("received finished flag",2);
            }
            else{
                String sub = topic.substring(topic.indexOf("/")+1);
                int i = Integer.valueOf(sub.substring(0,sub.indexOf("/")));
                Analyzer analyzer =analyzers.get(analyzers.size()-1-instanceCount+i);
                if(analyzer.time !=null){
                    analyzer.averageDelay = analyzer.averageDelay +Duration.between(analyzer.time, LocalDateTime.now()).toMillis();
                }
                analyzer.time = LocalDateTime.now();
                if(analyzer.responseTime ==-1){
                    analyzer.responseTime = Duration.between(roundStart, LocalDateTime.now()).toMillis();

                }
                analyzer.add(Long.valueOf(message.toString()));
            }
        }
        else if(topic.contains("messages/dropped")){
            if(state<0) {
                Log.printLog(topic + " " + message, 1);
                totalDropped++;
            }
        }

    }
    static void finalAnalyze(){
        Log.printLog("test finished",0);
    }

}
