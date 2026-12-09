package br.com.oltmap.service;

import java.net.InetAddress;
import java.util.concurrent.TimeUnit;

public class IcmpService {
    public ResultadoPing testar(String ip, int timeoutMs) {
        long inicio = System.nanoTime();
        try {
            boolean ok = InetAddress.getByName(ip).isReachable(timeoutMs);
            double ms = (System.nanoTime()-inicio)/1_000_000.0;
            return new ResultadoPing(ok, ok ? ms : -1);
        } catch (Exception e) {
            return new ResultadoPing(false, -1);
        }
    }
    public record ResultadoPing(boolean online, double latenciaMs) {}
}
