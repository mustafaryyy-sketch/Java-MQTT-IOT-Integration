# Projeto MQTT - Publisher e Subscriber em Java

Este projeto demonstra a comunicacao IoT utilizando o protocolo MQTT atraves da biblioteca Eclipse Paho, integrando com o broker do Adafruit IO.

## Tecnologias Utilizadas
* Java 25
* Maven (Gerenciamento de dependencias)
* Eclipse Paho (Cliente MQTTv3)
* Dotenv-java (Gerenciamento de variaveis de ambiente)
* JUnit (Testes Unitarios)

## Configuracao do Ambiente

1. Clone ou baixe este repositorio.
2. Na raiz do projeto, crie um arquivo chamado `.env` baseado nas credenciais do seu broker. (Nao comite este arquivo!).

Exemplo de conteudo do `.env`:
```env
ADAFRUIT_USERNAME=seu_usuario
ADAFRUIT_AIO_KEY=sua_chave_secreta
MQTT_BROKER=tcp://io.adafruit.com:1883
FEED_NAME=nome_do_feed