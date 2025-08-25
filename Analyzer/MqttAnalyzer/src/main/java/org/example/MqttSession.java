package org.example;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

public class MqttSession {
    String broker;
    MqttClient client;
    String id;

    public MqttSession(String brokerAddress, String inputId){
        broker =brokerAddress;
        id =inputId;
    }

    /**
     * @author Songpeng Liu
     * @date 5/17/2024
     * @description connect
     * @return void
     * @throws RuntimeException
     */
    public void connect(){
        try {
            client= new MqttClient(broker, id, new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(false);
            options.setCleanSession(true);
            options.setConnectionTimeout(10);
            options.setKeepAliveInterval(10);
            client.connect(options);

        } catch (MqttException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * @author Songpeng Liu
     * @date 5/17/2024
     * @description setListener
     * @return void
     * @throws RuntimeException
     */
    public void setListener(){
        if(client ==null || !client.isConnected()){
            return;
        }

        client.setCallback(new MqttCallback() {
            public void connectionLost(Throwable cause) {
                Log.printLog("Lost connect to " + broker + " due to: " + cause.getCause(), 1);
                try {
                    client.reconnect();
                } catch (MqttException e) {
                    throw new RuntimeException(e);
                }
            }

            public void messageArrived(String topic, MqttMessage message) {
                Log.printLog(topic + " " + message.toString(), 2);
                App.messageAnalyze(topic, message);
            }
            public void deliveryComplete(IMqttDeliveryToken token) {
                Log.printLog("delivery: " + token.isComplete(), 2);
            }
        });
    }

    /**
     * @author Songpeng Liu
     * @date 5/17/2024
     * @description sendMessage
     * @param topic
     * @param message
     * @param qos
     * @return void
     * @throws RuntimeException
     */
    public void sendMessage(String topic, String message, int qos){

        if(client ==null || !client.isConnected()){
            return;
        }
        MqttMessage mqttMessage = new MqttMessage(message.getBytes());
        mqttMessage.setQos(qos);
        try {
            client.publish(topic, mqttMessage);
            Log.printLog(topic+" "+message,2);
        } catch (MqttException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * @author Songpeng Liu
     * @date 5/17/2024
     * @description subscribe
     * @param topic
     * @param qos
     * @return void
     * @throws RuntimeException
     */
    public void subscribe(String topic, int qos){
        try {
            client.subscribe(topic,qos);
        } catch (MqttException e) {
            throw new RuntimeException(e);
        }
    }
    public void unsubscribe(String topic){
        try {
            client.unsubscribe(topic);
        } catch (MqttException e) {
            throw new RuntimeException(e);
        }
    }
    public void disConnect(){
        try {
            if(client ==null || !client.isConnected()){
                return;
            }
            client.disconnect();
            client.close();
        } catch (MqttException e) {
            throw new RuntimeException(e);
        }
    }
    public void reConnect(){
        try {
            client.reconnect();
        } catch (MqttException e) {
            throw new RuntimeException(e);
        }
    }
    public boolean isConnected(){
        return client.isConnected();
    }
}
