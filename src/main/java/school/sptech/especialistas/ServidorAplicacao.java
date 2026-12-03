package school.sptech.especialistas;

import school.sptech.RecursoMonitorado;

public class ServidorAplicacao extends RecursoMonitorado {

    private Integer latenciaP99Ms;
    private Integer threadsAtivas;

    public ServidorAplicacao() {
    }

    public ServidorAplicacao(Integer id, String hostname, String ambiente,
                             Double usoCpuPercentual, Double usoRamPercentual,
                             Integer latenciaP99Ms, Integer threadsAtivas) {
        super(id, hostname, ambiente, usoCpuPercentual, usoRamPercentual);
        setLatenciaP99Ms(latenciaP99Ms);
        setThreadsAtivas(threadsAtivas);
    }

    @Override
    public String getTipoRecurso() {
        return "SERVIDOR_APLICACAO";
    }

    @Override
    public Double calcularIndicePressao() {
        double penalidadeLatencia = latenciaP99Ms > 20 ? Math.min(20.0, (latenciaP99Ms - 20) * 0.5) : 0.0;
        double base = (getUsoCpuPercentual() * 0.55) + (getUsoRamPercentual() * 0.45);
        return Math.min(100.0, base + penalidadeLatencia);
    }

    public Integer getLatenciaP99Ms() {
        return latenciaP99Ms;
    }

    public void setLatenciaP99Ms(Integer latenciaP99Ms) {
        if (latenciaP99Ms == null || latenciaP99Ms < 0) {
            throw new IllegalArgumentException("Latencia p99 nao pode ser negativa.");
        }
        this.latenciaP99Ms = latenciaP99Ms;
    }

    public Integer getThreadsAtivas() {
        return threadsAtivas;
    }

    public void setThreadsAtivas(Integer threadsAtivas) {
        if (threadsAtivas == null || threadsAtivas < 0) {
            throw new IllegalArgumentException("Threads ativas nao podem ser negativas.");
        }
        this.threadsAtivas = threadsAtivas;
    }
}