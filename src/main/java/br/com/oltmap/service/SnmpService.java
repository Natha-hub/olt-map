package br.com.oltmap.service;

import br.com.oltmap.model.Equipamento;

import org.snmp4j.*;
import org.snmp4j.smi.*;
import org.snmp4j.event.ResponseEvent;
import org.snmp4j.mp.SnmpConstants;
import org.snmp4j.transport.DefaultUdpTransportMapping;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class SnmpService {

    private static final String IN = "1.3.6.1.2.1.31.1.1.1.6.";
    private static final String OUT = "1.3.6.1.2.1.31.1.1.1.10.";
    private static final String NAME = "1.3.6.1.2.1.31.1.1.1.1.";
    private static final String OPER = "1.3.6.1.2.1.2.2.1.8.";

    private final Map<Long, Amostra> anteriores = new ConcurrentHashMap<>();

    public ResultadoSnmp consultar(Equipamento e) throws Exception {

        int idx = e.getIndiceInterface() <= 0
                ? 1
                : e.getIndiceInterface();

        int porta = e.getPortaSnmp() <= 0
                ? 161
                : e.getPortaSnmp();

        String comunidade = e.getComunidadeSnmp();

        if (comunidade == null || comunidade.isBlank()) {
            throw new IllegalStateException("Comunidade SNMP não configurada.");
        }

        try (TransportMapping<UdpAddress> transport =
                     new DefaultUdpTransportMapping()) {

            Snmp snmp = new Snmp(transport);

            try {
                transport.listen();

                CommunityTarget<UdpAddress> target = new CommunityTarget<>();

                target.setCommunity(new OctetString(comunidade));
                target.setAddress(new UdpAddress(
                        e.getIpGerencia() + "/" + porta
                ));
                target.setRetries(1);
                target.setTimeout(1800);
                target.setVersion(SnmpConstants.version2c);

                PDU pdu = new PDU();
                pdu.setType(PDU.GET);

                pdu.add(new VariableBinding(new OID(NAME + idx)));
                pdu.add(new VariableBinding(new OID(IN + idx)));
                pdu.add(new VariableBinding(new OID(OUT + idx)));
                pdu.add(new VariableBinding(new OID(OPER + idx)));

                ResponseEvent<UdpAddress> event = snmp.get(pdu, target);

                if (event == null || event.getResponse() == null) {
                    throw new IllegalStateException(
                            "Sem resposta SNMP. Verifique UDP/161, comunidade e firewall."
                    );
                }

                PDU response = event.getResponse();

                if (response.getErrorStatus() != PDU.noError) {
                    throw new IllegalStateException(
                            response.getErrorStatusText()
                    );
                }

                String nome = response.get(0).getVariable().toString();
                long in = response.get(1).getVariable().toLong();
                long out = response.get(2).getVariable().toLong();
                String oper = response.get(3).getVariable().toString();

                long agora = System.currentTimeMillis();

                Amostra ant = anteriores.put(
                        e.getId(),
                        new Amostra(in, out, agora)
                );

                double rx = 0;
                double tx = 0;

                if (ant != null && agora > ant.tempo()) {

                    double seg = (agora - ant.tempo()) / 1000.0;

                    rx = Math.max(
                            0,
                            (in - ant.in()) * 8.0 / seg / 1_000_000.0
                    );

                    tx = Math.max(
                            0,
                            (out - ant.out()) * 8.0 / seg / 1_000_000.0
                    );
                }

                return new ResultadoSnmp(nome, rx, tx, oper);

            } finally {
                snmp.close();
            }
        }
    }

    private record Amostra(long in, long out, long tempo) {}

    public record ResultadoSnmp(
            String interfaceNome,
            double entradaMbps,
            double saidaMbps,
            String statusInterface
    ) {}
}
