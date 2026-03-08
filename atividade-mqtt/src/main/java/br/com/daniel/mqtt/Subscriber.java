package br.com.daniel.mqtt;

import io.github.cdimascio.dotenv.Dotenv;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.util.logging.Level;
import java.util.logging.Logger;

public class Subscriber {
    private static final Logger LOGGER = Logger.getLogger(Subscriber.class.getName());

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
        String clientId = String.format("JavaSubscriber_%d", System.currentTimeMillis());

        try {
            @SuppressWarnings("resource")
            MqttClient sampleClient = new MqttClient(broker, clientId, new MemoryPersistence());
            
            MqttConnectOptions connOpts = new MqttConnectOptions();
            connOpts.setCleanSession(true);
            connOpts.setUserName(username);
            connOpts.setPassword(aioKey.toCharArray());
            connOpts.setAutomaticReconnect(true);
            connOpts.setConnectionTimeout(10);
            connOpts.setKeepAliveInterval(60);

            sampleClient.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    LOGGER.warning("Conexao perdida com o broker. Iniciando rotina de reconexao automatica...");
                }

                @Override
                public void messageArrived(String topic, MqttMessage message) {
                    String payload = new String(message.getPayload());
                    LOGGER.info(String.format("Mensagem interceptada. Topico: [%s] | Carga de Dados: [%s]", topic, payload));
                }

                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    // Sem acao no contexto de subscriber
                }
            });

            LOGGER.info(String.format("Iniciando conexao com broker MQTT: %s", broker));
            sampleClient.connect(connOpts);
            LOGGER.info("Conexao estabelecida com sucesso.");

            sampleClient.subscribe(topic);
            LOGGER.info(String.format("Inscricao registrada no topico: %s. Aguardando processamento de dados...", topic));

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    LOGGER.info("Sinal de interrupcao recebido. Finalizando processos pendentes...");
                    if (sampleClient != null && sampleClient.isConnected()) {
                        sampleClient.disconnect();
                    }
                    if (sampleClient != null) {
                        sampleClient.close();
                    }
                    LOGGER.info("Recursos de rede liberados e cliente finalizado.");
                } catch (MqttException e) {
                    LOGGER.log(Level.SEVERE, "Falha durante o encerramento forcado dos recursos MQTT", e);
                }
            }));

        } catch (MqttException me) {
            LOGGER.log(Level.SEVERE, String.format("Falha na comunicacao MQTT. Reason Code: %d", me.getReasonCode()), me);
            System.exit(1);
        }
    }
}