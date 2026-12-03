package school.sptech;

import school.sptech.especialistas.BancoDadosInstancia;
import school.sptech.especialistas.ServidorAplicacao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class CentralMonitoramento {

    private final String nomeCentral;
    private final List<RecursoMonitorado> recursos;

    public CentralMonitoramento(String nomeCentral) {
        if (nomeCentral == null || nomeCentral.isBlank()) {
            throw new IllegalArgumentException("Nome da central nao pode ser vazio.");
        }
        this.nomeCentral = nomeCentral.trim();
        this.recursos = new ArrayList<>();
    }

    public void sincronizarRecursos(List<RecursoMonitorado> novosRecursos) {
        this.recursos.clear();
        if (novosRecursos != null) {
            this.recursos.addAll(novosRecursos);
        }
    }

    public void adicionar(RecursoMonitorado recurso) {
        if (recurso == null) {
            throw new IllegalArgumentException("Recurso nao pode ser nulo.");
        }
        this.recursos.add(recurso);
    }

    public List<RecursoMonitorado> getRecursos() {
        return List.copyOf(recursos);
    }

    public String getNomeCentral() {
        return nomeCentral;
    }

    public List<ServidorAplicacao> getServidoresAplicacao() {
        return recursos.stream()
                .filter(ServidorAplicacao.class::isInstance)
                .map(ServidorAplicacao.class::cast)
                .toList();
    }

    public List<BancoDadosInstancia> getBancosDados() {
        return recursos.stream()
                .filter(BancoDadosInstancia.class::isInstance)
                .map(BancoDadosInstancia.class::cast)
                .toList();
    }

    public List<RecursoMonitorado> buscarEmAlerta() {
        return recursos.stream()
                .filter(RecursoMonitorado::estaEmAlerta)
                .toList();
    }

    public Optional<RecursoMonitorado> buscarMaiorPressao() {
        return recursos.stream()
                .max(Comparator.comparingDouble(RecursoMonitorado::calcularIndicePressao));
    }

    public double calcularMediaCpu() {
        if (recursos.isEmpty()) {
            return 0.0;
        }
        return recursos.stream()
                .mapToDouble(RecursoMonitorado::getUsoCpuPercentual)
                .average()
                .orElse(0.0);
    }
}