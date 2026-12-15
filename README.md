# NetWatch

Monitor de disponibilidade e latência de rede em Java (CLI) com testes concorrentes via socket TCP e consulta manual em tempo real.

## Funcionalidades
- **Monitoramento periódico:** verifica continuamente a disponibilidade de múltiplos hosts via conexão TCP, calculando latência em milissegundos (`ms`) e percentual de perda de pacotes.
- **Execução concorrente:** utiliza `ExecutorService` para testar hosts em paralelo e `CopyOnWriteArrayList` para leitura e adição segura durante a execução.
- **CLI interativa:** lê comandos em uma thread dedicada sem bloquear o ciclo automático de monitoramento.

## Tecnologias
- Java 21+
- Apache Maven
- Java Sockets (`java.net.Socket`) e Concorrência (`java.util.concurrent`)

## Como compilar e executar

### Pré-requisitos
- JDK 21 (ou superior compatível com o `pom.xml`)
- Apache Maven

### Build e execução
```bash
mvn clean package
java -jar target/net-watch-1.0-SNAPSHOT.jar
```

## Comandos durante a execução
- `<ip>[:porta]` — executa um teste imediato no alvo informado (porta padrão: `80`).
  - Exemplo: `1.1.1.1:53` ou `192.168.1.1`
- `add <ip>[:porta]` — adiciona um novo alvo à lista de monitoramento contínuo e realiza o primeiro teste imediatamente.
  - Exemplo: `add 8.8.8.8:443`
- `Ctrl + C` — encerra a aplicação.

## Estrutura do projeto
```text
net-watch/
├── src/main/java/com/mycompany/net/watch/
│   ├── Host.java        # Modelo do alvo, execução do teste TCP e cálculo de latência/perda
│   └── NetWatch.java    # Loop principal, pool de threads e interface CLI
└── pom.xml              # Configuração de build Maven
```
