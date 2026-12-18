package web.trabalhodaw1.service;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.stereotype.Service;

import web.trabalhodaw1.report.JaspersoftUtil;

@Service
public class RelatoriosService {

    private final DataSource dataSource;
    private final JaspersoftUtil jaspersoftUtil;

    public RelatoriosService(DataSource dataSource, JaspersoftUtil jaspersoftUtil) {
        this.dataSource = dataSource;
        this.jaspersoftUtil = jaspersoftUtil;
    }

    public byte[] gerarRelatorioClientesAlugueis() {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("TITULO", "Relatório de Clientes e seus Aluguéis");
        return jaspersoftUtil.gerarRelatorio("/relatorios/relatorio_clientes_alugueis.jasper", parametros, dataSource);
    }

    public byte[] gerarRelatorioCarrosAlugueis() {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("TITULO", "Relatório da Frota e Histórico de Locações");
        return jaspersoftUtil.gerarRelatorio("/relatorios/relatorio_carros_alugueis.jasper", parametros, dataSource);
    }
}
