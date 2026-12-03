package school.sptech;

import school.sptech.especialistas.BancoDadosInstancia;
import school.sptech.especialistas.ServidorAplicacao;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        ConexaoH2 conexaoH2 = new ConexaoH2();
        RecursoMonitoradoDao dao = new RecursoMonitoradoDao(conexaoH2);
        CentralMonitoramento central = new CentralMonitoramento("Central B3 Telemetria");

        // 1. CREATE
        RecursoMonitorado appCriado = dao.inserir(
                new ServidorAplicacao(null, "matching-engine-01", "producao", 78.5, 64.0, 28, 320)
        );
        RecursoMonitorado dbCriado = dao.inserir(
                new BancoDadosInstancia(null, "market-data-db-01", "producao", 62.0, 86.0, 24.0, 145)
        );
        System.out.println("Criados -> " + appCriado + " | " + dbCriado);

        // 2. READ (todos, por ID e por filtro)
        List<RecursoMonitorado> todos = dao.listarTodos();
        central.sincronizarRecursos(todos);
        System.out.println("Total na central: " + central.getRecursos().size());
        System.out.println("Media de CPU: %.2f%%".formatted(central.calcularMediaCpu()));
        System.out.println("Recursos em alerta: " + central.buscarEmAlerta().size());

        dao.buscarPorId(appCriado.getId())
                .ifPresent(r -> System.out.println("Busca por ID: " + r));

        // 3. UPDATE
        if (appCriado instanceof ServidorAplicacao appAtualizado) {
            appAtualizado.setUsoCpuPercentual(88.0);
            appAtualizado.setLatenciaP99Ms(35);
            boolean atualizado = dao.atualizar(appAtualizado);
            System.out.println("Atualizado matching-engine-01: " + atualizado);
        }

        // 4. DELETE
        boolean removido = dao.excluirPorId(dbCriado.getId());
        System.out.println("Removido market-data-db-01: " + removido);
    }
}