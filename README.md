# Chat Cliente-Servidor em Java

Aplicação simples de chat em tempo real desenvolvida em Java utilizando sockets TCP e interface gráfica com Swing.

## Funcionalidades

- Comunicação em tempo real via TCP Sockets
- Suporte a múltiplos clientes simultâneos
- Interface gráfica com Swing
- Envio de mensagens pela tecla **Enter**
- Nome de usuário personalizado
- Detecção de entrada e saída de usuários

## Screenshots

### Tela do Servidor
![Tela do Servidor](prints/servidor.png)

### Tela do Cliente
![Tela do Cliente](prints/cliente.png)

### Chat em funcionamento (dois clientes)
![Chat em funcionamento](prints/chat-duplo.png)

## Como Executar

### 1. Compilar e Rodar o Servidor

```bash
javac Servidor.java
java Servidor
```
### 2. Compilar e Rodar o Cliente
```bash
javac Cliente.java
java Cliente
```

Preencha o IP (127.0.0.1 para testes locais), a porta e o seu nome.

## Tecnologias Utilizadas
- Java 8+
- Socket Programming (TCP)
- Multi-threading
- Swing (GUI)
- CopyOnWriteArrayList para thread-safety
