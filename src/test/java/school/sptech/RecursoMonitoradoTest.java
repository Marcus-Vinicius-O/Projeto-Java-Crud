package school.sptech;

import org.junit.jupiter.api.Test;
import school.sptech.especialistas.BancoDadosInstancia;
import school.sptech.especialistas.ServidorAplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecursoMonitoradoTest {

    @Test
    void deveCalcularPressaoEAlertaParaServidorAplicacao() {
        ServidorAplicacao servidor = new ServidorAplicacao(
                1, "app-01", "prod", 85.0, 80.0, 30, 200
        );

        assertEquals("SERVIDOR_APLICACAO", servidor.getTipoRecurso());
        assertEquals(87.75, servidor.calcularIndicePressao(), 0.01);
        assertTrue(servidor.estaEmAlerta());
    }

    @Test
    void deveCalcularPressaoParaBancoDadosInstancia() {
        BancoDadosInstancia db = new BancoDadosInstancia(
                2, "db-01", "prod", 40.0, 50.0, 10.0, 80
        );

        assertEquals("BANCO_DADOS", db.getTipoRecurso());
        assertEquals(37.0, db.calcularIndicePressao(), 0.01);
        assertFalse(db.estaEmAlerta());
    }

    @Test
    void deveRejeitarCpuForaDoIntervalo() {
        assertThrows(IllegalArgumentException.class, () ->
                new ServidorAplicacao(null, "app-02", "prod", 120.0, 50.0, 10, 50)
        );
    }
}