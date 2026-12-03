package school.sptech.especialistas;

import school.sptech.RecursoMonitorado;

public class BancoDadosInstancia extends RecursoMonitorado {

    private Double ioWaitPercentual;
    private Integer conexoesAtivas;

    public BancoDadosInstancia() {
    }

    public BancoDadosInstancia(Integer id, String hostname, String ambiente,
                               Double usoCpuPercentual, Double usoRamPercentual,
                               Double ioWaitPercentual, Integer conexoesAtivas) {
        super(id, hostname, ambiente, usoCpuPercentual, usoRamPercentual);
        setIoWaitPercentual(ioWaitPercentual);
        setConexoesAtivas(conexoesAtivas);
    }

    @Override
    public String getTipoRecurso() {
        return "BANCO_DADOS";
    }

    @Override
    public Double calcularIndicePressao() {
        double base = (getUsoRamPercentual() * 0.45)
                + (getUsoCpuPercentual() * 0.30)
                + (ioWaitPercentual * 0.25);
        return Math.min(100.0, base);
    }

    public Double getIoWaitPercentual() {
        return ioWaitPercentual;
    }

    public void setIoWaitPercentual(Double ioWaitPercentual) {
        if (ioWaitPercentual == null || ioWaitPercentual < 0.0 || ioWaitPercentual > 100.0) {
            throw new IllegalArgumentException("IO wait deve estar entre 0 e 100.");
        }
        this.ioWaitPercentual = ioWaitPercentual;
    }

    public Integer getConexoesAtivas() {
        return conexoesAtivas;
    }

    public void setConexoesAtivas(Integer conexoesAtivas) {
        if (conexoesAtivas == null || conexoesAtivas < 0) {
            throw new IllegalArgumentException("Conexoes ativas nao podem ser negativas.");
        }
        this.conexoesAtivas = conexoesAtivas;
    }
}