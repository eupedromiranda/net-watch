package com.mycompany.net.watch;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NetWatch {

    private static final int TIMEOUT_MS = 2000;

    public static void main(String[] args) throws InterruptedException {
        List<Host> hosts = new CopyOnWriteArrayList<>(List.of(
            new Host("Google DNS", "8.8.8.8", 53),
            new Host("Cloudflare DNS", "1.1.1.1", 53),
            new Host("Host Teste Falha", "192.0.2.1", 80)
        ));

        ExecutorService executor = Executors.newCachedThreadPool();
        DateTimeFormatter horaFmt = DateTimeFormatter.ofPattern("HH:mm:ss");

        System.out.println("=== NET-WATCH INICIADO ===");
        System.out.println("Comandos no terminal:");
        System.out.println("  <ip>[:porta]      -> testa na hora (porta padrao: 80)");
        System.out.println("  add <ip>[:porta]  -> adiciona ao monitoramento continuo");

        iniciarLeitorConsole(hosts, executor);

        while (true) {
            String horaAtual = LocalTime.now().format(horaFmt);
            System.out.println("\n[" + horaAtual + "] Testando hosts...");

            for (Host host : hosts) {
                executor.submit(() -> testarHost(host));
            }

            Thread.sleep(5000);
        }
    }

    private static void iniciarLeitorConsole(List<Host> hosts, ExecutorService executor) {
        Thread leitor = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
                String linha;
                while ((linha = reader.readLine()) != null) {
                    String entrada = linha.trim();
                    if (entrada.isEmpty()) continue;

                    boolean adicionarNaLista = false;
                    if (entrada.toLowerCase().startsWith("add ")) {
                        adicionarNaLista = true;
                        entrada = entrada.substring(4).trim();
                    }

                    Alvo alvo = parseAlvo(entrada);
                    if (alvo == null) {
                        System.out.println("[AVISO] Formato invalido. Use <ip>[:porta] ou add <ip>[:porta]");
                        continue;
                    }

                    Host hostManual = new Host(adicionarNaLista ? "Monitorado" : "Consulta Manual", alvo.ip, alvo.porta);
                    if (adicionarNaLista) {
                        hosts.add(hostManual);
                        System.out.println("[INFO] Adicionado a lista continua: " + alvo.ip + ":" + alvo.porta);
                    }

                    executor.submit(() -> testarHost(hostManual));
                }
            } catch (IOException e) {
                System.out.println("[ERRO] Falha ao ler entrada do console: " + e.getMessage());
            }
        });
        leitor.setName("console-input-thread");
        leitor.setDaemon(true);
        leitor.start();
    }

    private static Alvo parseAlvo(String entrada) {
        String ip = entrada;
        int porta = 80;

        if (entrada.contains(":")) {
            String[] partes = entrada.split(":", 2);
            ip = partes[0].trim();
            try {
                porta = Integer.parseInt(partes[1].trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }

        if (ip.isEmpty() || porta < 1 || porta > 65535) {
            return null;
        }

        return new Alvo(ip, porta);
    }

    private static void testarHost(Host host) {
        Instant inicio = Instant.now();

        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host.getIp(), host.getPorta()), TIMEOUT_MS);
            long latenciaMs = Duration.between(inicio, Instant.now()).toMillis();

            host.registrarSucesso();
            System.out.printf("[ONLINE]  %-22s (%s:%d) -> %d ms | Perda: %.1f%%%n",
                    host.getNome(), host.getIp(), host.getPorta(), latenciaMs, host.getPerdaPacotes());

        } catch (IOException e) {
            host.registrarFalha();
            System.out.printf("[OFFLINE] %-22s (%s:%d) -> TIMEOUT | Perda: %.1f%%%n",
                    host.getNome(), host.getIp(), host.getPorta(), host.getPerdaPacotes());
        }
    }

    private record Alvo(String ip, int porta) {}
}