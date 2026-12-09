package br.com.oltmap.model;

public class EstadoMonitoramento {
    private final String nome, ip, status, interfaceNome;
    private final double latenciaMs, entradaMbps, saidaMbps;
    private final String detalhe;

    public EstadoMonitoramento(String nome, String ip, String status,
            double latenciaMs, String interfaceNome, double entradaMbps,
            double saidaMbps, String detalhe) {
        this.nome=nome; this.ip=ip; this.status=status; this.latenciaMs=latenciaMs;
        this.interfaceNome=interfaceNome; this.entradaMbps=entradaMbps;
        this.saidaMbps=saidaMbps; this.detalhe=detalhe;
    }
    public String getNome(){return nome;}
    public String getIp(){return ip;}
    public String getStatus(){return status;}
    public double getLatenciaMs(){return latenciaMs;}
    public String getInterfaceNome(){return interfaceNome;}
    public double getEntradaMbps(){return entradaMbps;}
    public double getSaidaMbps(){return saidaMbps;}
    public String getDetalhe(){return detalhe;}
}
