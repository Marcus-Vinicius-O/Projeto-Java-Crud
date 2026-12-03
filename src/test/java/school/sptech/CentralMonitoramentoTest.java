package school.sptech;

import org.junit.jupiter.api.Test;
import school.sptech.especialistas.BancoDadosInstancia;
import school.sptech.especialistas.ServidorAplicacao;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CentralMonitoramentoTest {

    @Test
    void deveFiltrarEspecialistasCalcularMediaEIdentificarAlerta() {
        CentralMonitoramento central = new CentralMonitoramento("Central Teste");
        ServidorAplicacao app = new ServidorAplicacao(1, "srv-app", "prod", 90.0, 85.0, 25, 150);
        BancoDadosInstancia db = new BancoDadosInstancia(2, "srv-db", "prod", 50.0, 60.0, 12.0, 90);

        central.adicionar(app);
        central.adicionar(db);

        assertEquals(1, central.getServidoresAplicacao().size());
        assertEquals(1, central.getBancosDados().size());
        assertEquals(70.0, central.calcularMediaCpu(), 0.01);
        assertEquals(List.of(app), central.buscarEmAlerta());
        assertTrue(central.buscarMaiorPressao().isPresent());
        assertEquals(app, central.buscarMaiorPressao().get());
    }
}