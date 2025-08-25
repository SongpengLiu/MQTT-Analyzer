# COMP6331-Assignment-3: Testing MQTT
## Introduction
This are Java-based MQTT Publisher and Analyzer.
<br>All log will be stored in log.txt appendantly.

## Requirements
- Java Development Kit (JDK) 8 or above (compiling with JDK 20 is recommended).
- Network connection with the server

## Running the APP
- Pleas run the Publisher first, use the following command in the directory containing  publisher.jar:
- `java -jar publisher.jar tcp://hostname:port`
### Examples
- `java -jar publisher.jar tcp://127.0.0.1:1883`

- Pleas run the Analyzer later on another window, use the following command in the directory containing  analyzer.jar:
- `java -jar analyzer.jar tcp://hostname:port`
### Examples
- `java -jar analyzer.jar tcp://127.0.0.1:1883`

### Compilation and Running through Source Code
Compilation and Running through Source Code please use IDE because there are multiple classes. Idea is recommended.

## APP Structure
This Java developed Publisher and Analyzer are easy to extend and modify. To change to frequently used parameter like delay, instances, Publisher QoS, Analyzer QoS, just modify the static parameter in the App class in Analyzer. 
In Analyzer, there are 3 classes; the Log class is primarily for recording and printing the log information; the MqttSession class is used to manage an MQTT session, and each session is an object of it; the Analyzer class is used to record and analyze the published information; the App is the core function which is used to manage the enter test. In Publisher, there is no Analyzer class, and the App was modified to publish information, while the Log and MqttSession maintain the same with Analyzer.