package org.example;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class Analyzer {
//    List<Long> record = new LinkedList<>();
    int duration;

    int instanceNumber;
    int remoteQos;
    int localQos;
    int delay;
    long size;
    long counter;
    long missOrder;

    public long responseTime = -1;

    public long averageDelay =0;
    public LocalDateTime time;

    public Analyzer(int instanceNumber,  int delay, int remoteQos, int localQos, int duration){
        this.duration =duration;
        this.instanceNumber = instanceNumber;
        this.remoteQos =remoteQos;
        this.localQos = localQos;
        this.delay = delay;
        this.size =0;
        this.counter =-1;
        this.missOrder =0;
    }

    public void add(Long element){
        size++;
        if(counter!=element-1){
            missOrder++;
        }
        if(element>counter){
            counter = element;
        }
    }
    public long getSize(){
        return size;
    }
    public Long getMissOrder(){
        return missOrder;
    }
    public Long getLost(){
        return counter +1 - size;
    }
    public String toString(){
        if(size>0) {
            return "remote instance number:" + instanceNumber + ", delay: " + delay + ", remoteQos: " + remoteQos + ", localQos: " + localQos + ", duration: " + duration + "s\n"
                    + "message rate per-second (count): " + (double) getSize() / (double) duration + "(" + getSize() + ")"
                    + ", lost percentage (lost count): " + (double) getLost() / (double) getSize() + "(" + getLost() + ")"
                    + ", miss order percentage (miss order count): " + (double) getMissOrder() / (double) getSize() + "(" + getMissOrder() + ")"
                    + ", response time: " + responseTime + "ms"
                    + ", average delay: " + averageDelay + "ms";
        }
        else{
            return "remote instance number:" + 0 + ", delay: " + 0 + ", remoteQos: " + 0 + ", localQos: " + 0 + ", duration: " + 0 + "s\n"
                    + "message rate per-second (count): " + 0 + "(" + 0 + ")"
                    + ", lost percentage (lost count): " + 0 + "(" + 0 + ")"
                    + ", miss order percentage (miss order count): " + 0 + "(" +0 + ")"
                    + ", response time: " + 0 + "ms"
                    + ", average delay: " + 0 + "ms";
        }
    }
}
