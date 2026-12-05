/*
 * @@file: 
 * @@brief: 
 * @@author: Vivek
 * @@date: 
 */
package com.device.mqtt;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.stereotype.Component;

import com.device.router.MqttMessageRouter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class MqttCallbackHandler implements MqttCallbackExtended {

    private final MqttMessageRouter router;
    private MqttClient mqttClient;

    public void setMqttClient(MqttClient mqttClient) {
        this.mqttClient = mqttClient;
    }

    @Override
    public void connectionLost(Throwable cause) {

        log.error("Mqtt Connection lost : ", cause);

    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {

        router.route(topic, message.getPayload());

    }

    @Override
    public void connectComplete(boolean reconnect, String serverURI) {
        try {
            mqttClient.subscribe("company/+/device/+/#", 1);

            log.info("Subscribed after reconnect={}, uri={}", reconnect, serverURI);

        } catch (Exception e) {

            log.error("Resubscribe failed", e);
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {

        log.info("Delivery Complete for token : " + token);
    }

}
