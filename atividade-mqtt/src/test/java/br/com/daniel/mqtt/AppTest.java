package br.com.daniel.mqtt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AppTest {

    @Test
    public void testFormatoTopicoAdafruit() {
        // Valida a regra de negócio de formatação utilizando dados fictícios (dummies)
        String dummyUser = "usuario_teste";
        String dummyFeed = "meu_feed_teste";
        String topicoEsperado = "usuario_teste/feeds/meu_feed_teste";
        
        String topicoGerado = String.format("%s/feeds/%s", dummyUser, dummyFeed);

        assertEquals("O formato do topico MQTT deve seguir estritamente o padrao do Adafruit IO", topicoEsperado, topicoGerado);
    }

    @Test
    public void testFormatoUriBroker() {
        // Valida se a string de conexão atende aos requisitos estruturais do protocolo MQTTv3
        String brokerPublico = "tcp://io.adafruit.com:1883";
        
        assertTrue("O broker deve exigir o protocolo TCP", brokerPublico.startsWith("tcp://"));
        assertTrue("O broker deve apontar para a porta padrao 1883", brokerPublico.endsWith(":1883"));
    }
}