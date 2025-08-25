package org.example;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import static java.lang.Thread.sleep;

/**
 * Hello world!
 */
public class App {
    static int qos = -1;
    static int delay = -1;
    static int instance = -1;
    static int requestCount = 0;

    static MqttSession publishListen;

    static final int TOTAL_INSTANCE =5;
    static List<MqttSession> publishers =new LinkedList<>();
    static long count = 0;
    static LocalDateTime startTime;
    static int duration =-1;
    static String broker;

    static boolean startFlag =false;

    /**
     * @author Songpeng Liu
     * @date 5/17/2024
     * @description main
     * @param args
     * @return void
     * @throws RuntimeException
     */
    public static void main(String[] args) {
        if (args.length == 1) {
            broker = args[0];
        } else {
            System.out.println("Input invalid");
            System.exit(0);
        }
        Log.setLogLevel(1);
        publishListen = new MqttSession(broker,"PublishListener");
        publishListen.connect();
        publishListen.setListener();
        publishListen.subscribe("request/#", 0);
        for(int i=1;i<=TOTAL_INSTANCE;i++) {
            MqttSession m =new MqttSession(broker, "pub-"+i);
            m.connect();
            publishers.add(m);
        }
    }

    /**
     * @author Songpeng Liu
     * @date 5/17/2024
     * @description messageAnalyze
     * @param topic
     * @param message
     * @return void
     * @throws RuntimeException
     */
    static void messageAnalyze(String topic, MqttMessage message){
        if(topic.contains("request")){
            requestCount++;
        }
        if(topic.contains("qos")){
            qos  = Integer.valueOf(message.toString());
        }
        else if(topic.contains("delay")){
            delay  = Integer.valueOf(message.toString());
        }
        else if(topic.contains("instance")){
            int ins  = Integer.valueOf(message.toString());
            if(ins>instance){
                instance =ins;
                for(int i=6;i<=instance;i++) {
                    MqttSession m = new MqttSession(broker, "pub-"+i);
                    m.connect();
                    publishers.add(m);
                }
            }
        }
        else if(topic.contains("duration")){
            duration  = Integer.valueOf(message.toString());
            startFlag =true;
        }

        if(requestCount>=4 && startFlag ==true){
            requestCount=0;
            startFlag =false;
            Log.printLog("receive: counter/"+instance+"/"+qos+"/"+delay+" Duration: " +duration,1);
            publish();
        }
    }


    /**
     * @author Songpeng Liu
     * @date 5/17/2024
     * @description publish messages
     * @return void
     * @throws RuntimeException
     */
    static void publish() {
        startTime = LocalDateTime.now();
        Log.printLog("publish start", 0);
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                if (Duration.between(startTime,LocalDateTime.now()).toMillis()>=duration*1000) {
                    Log.printLog("Sent message count: "+count,1);

                    // counter/<instance>/<qos>/<delay>
                    publishers.get(0).sendMessage("counter/" + instance + "/" + qos + "/" + delay,"finished",qos);
                    count =0;
                    this.cancel();

                    return;
                }
                else {
                    for (int i = 0; i < instance; i++) {
                        // counter/<instance>/<qos>/<delay>
                        String topic = "counter/" + (i + 1) + "/" + qos + "/" + delay;
                        publishers.get(i).sendMessage(topic,String.valueOf(count),qos);
                    }

                    count++;
                }
            }
        };
        Timer timer = new Timer();
        if(delay>0) {
            timer.scheduleAtFixedRate(timerTask, 0, delay);
        }
        else{
            while(true) {
                if (Duration.between(startTime, LocalDateTime.now()).toMillis() >= duration * 1000) {
                    Log.printLog("Sent message count: " + count, 1);
                    // counter/<instance>/<qos>/<delay>
                    publishers.get(0).sendMessage("counter/" + instance + "/" + qos + "/" + delay, "finished", qos);
                    count = 0;

                    return;
                } else {
                    for (int i = 0; i < instance; i++) {
                        // counter/<instance>/<qos>/<delay>
                        String topic = "counter/" + (i + 1) + "/" + qos + "/" + delay;
                        publishers.get(i).sendMessage(topic, String.valueOf(count), qos);
                    }
                    count++;
                }
            }
        }

    }

}
