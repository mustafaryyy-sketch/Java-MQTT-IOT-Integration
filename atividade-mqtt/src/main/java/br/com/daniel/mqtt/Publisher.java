package br.com.daniel.mqtt;

import io.github.cdimascio.dotenv.Dotenv;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.util.logging.Level;
import java.util.logging.Logger;

public class Publisher {
    private static final Logger LOGGER = Logger.getLogger(Publisher.class.getName());

    public static void main(String[] args) {
        Dotenv dotenv = null;
        try {
            dotenv = Dotenv.load();
        } catch (Exception e) {
            LOGGER.severe("Falha critica: Arquivo .env nao encontrado ou inacessivel na raiz do projeto.");
            System.exit(1);
        }

        String username = dotenv.get("ADAFRUIT_USERNAME");
        String aioKey = dotenv.get("ADAFRUIT_AIO_KEY");
        String broker = dotenv.get("MQTT_BROKER");
        String feedName = dotenv.get("FEED_NAME");
        
        if (username == null || aioKey == null || broker == null || feedName == null) {
            LOGGER.severe("Falha na inicializacao: Variaveis de ambiente obrigatorias ausentes no arquivo .env.");
            System.exit(1);
        }
        
        String topic = String.format("%s/feeds/%s", username, feedName);
        
        String content = "Hello World via Java Paho!";
        
        String clientId = String.format("JavaPublisher_%d", System.currentTimeMillis());
        int qos = 1;

        MqttConnectOptions connOpts = new MqttConnectOptions();
        connOpts.setCleanSession(true);
        connOpts.setUserName(username);
        connOpts.setPassword(aioKey.toCharArray());
        connOpts.setConnectionTimeout(10);

        try (MqttClient sampleClient = new MqttClient(broker, clientId, new MemoryPersistence())) {
            
            LOGGER.info(String.format("Iniciando conexao com broker MQTT: %s", broker));
            sampleClient.connect(connOpts);
            LOGGER.info("Conexao estabelecida com sucesso.");

            MqttMessage message = new MqttMessage(content.getBytes());
            message.setQos(qos);
            sampleClient.publish(topic, message);
            LOGGER.info(String.format("Mensagem publicada. Topico: [%s] | Payload: [%s]", topic, content));

            sampleClient.disconnect();
            LOGGER.info("Conexao encerrada de forma limpa.");
            System.exit(0);
            
        } catch (MqttException me) {
            LOGGER.log(Level.SEVERE, String.format("Falha na comunicacao MQTT. Reason Code: %d", me.getReasonCode()), me);
            System.exit(1);
        }
    }
}