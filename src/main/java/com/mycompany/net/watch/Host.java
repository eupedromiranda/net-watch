package com.mycompany.net.watch;

public class Host {
    private final String nome;
    private final String ip;
    private final int porta;
    private int totalTestes = 0;
    private int falhas = 0;

    public Host(String nome, String ip, int porta) {
        this.nome = nome;
        this.ip = ip;
        this.porta = porta;
    }

    public synchronized void registrarSucesso() {
        totalTestes++;
    }

    public synchronized void registrarFalha() {
        totalTestes++;
        falhas++;
    }

    public synchronized double getPerdaPacotes() {
        if (totalTestes == 0) return 0.0;
        return ((double) falhas / totalTestes) * 100.0;
    }

    public String getNome() { return nome; }
    public String getIp() { return ip; }
    public int getPorta() { return porta; }
}