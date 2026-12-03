package school.sptech;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import school.sptech.especialistas.BancoDadosInstancia;
import school.sptech.especialistas.ServidorAplicacao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecursoMonitoradoDaoTest {

    private RecursoMonitoradoDao dao;

    @BeforeEach
    void configurarBancoMemoria() throws SQLException {
        String urlIsolada = "jdbc:h2:mem:test_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        ConexaoH2 conexaoH2 = new ConexaoH2(urlIsolada, "sa", "");
        try (Connection conn = conexaoH2.obterConexao();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM recurso_monitorado");
        }
        this.dao = new RecursoMonitoradoDao(conexaoH2);
    }

    @Test
    void deveExecutarCicloCompletoCrudNoH2() {
        RecursoMonitorado inserido = dao.inserir(
                new ServidorAplicacao(null, "engine-test-01", "homolog", 55.0, 60.0, 18, 120)
        );
        assertNotNull(inserido.getId());

        Optional<RecursoMonitorado> buscado = dao.buscarPorId(inserido.getId());
        assertTrue(buscado.isPresent());
        assertEquals("engine-test-01", buscado.get().getHostname());

        inserido.setUsoCpuPercentual(82.0);
        assertTrue(dao.atualizar(inserido));

        Optional<RecursoMonitorado> atualizado = dao.buscarPorId(inserido.getId());
        assertTrue(atualizado.isPresent());
        assertEquals(82.0, atualizado.get().getUsoCpuPercentual());

        assertTrue(dao.excluirPorId(inserido.getId()));
        assertFalse(dao.buscarPorId(inserido.getId()).isPresent());
    }

    @Test
    void deveListarEFiltrarPorAmbiente() {
        dao.inserir(new ServidorAplicacao(null, "app-prod-1", "producao", 40.0, 50.0, 12, 80));
        dao.inserir(new BancoDadosInstancia(null, "db-homol-1", "homologacao", 30.0, 45.0, 5.0, 40));

        List<RecursoMonitorado> todos = dao.listarTodos();
        List<RecursoMonitorado> producao = dao.buscarPorAmbiente("PRODUCAO");

        assertEquals(2, todos.size());
        assertEquals(1, producao.size());
        assertEquals("app-prod-1", producao.get(0).getHostname());
    }
}