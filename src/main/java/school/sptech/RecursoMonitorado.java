package school.sptech;

public abstract class RecursoMonitorado {

    private Integer id;
    private String hostname;
    private String ambiente;
    private Double usoCpuPercentual;
    private Double usoRamPercentual;

    protected RecursoMonitorado() {
    }

    protected RecursoMonitorado(Integer id, String hostname, String ambiente,
                                Double usoCpuPercentual, Double usoRamPercentual) {
        this.id = id;
        setHostname(hostname);
        setAmbiente(ambiente);
        setUsoCpuPercentual(usoCpuPercentual);
        setUsoRamPercentual(usoRamPercentual);
    }

    public abstract String getTipoRecurso();

    public abstract Double calcularIndicePressao();

    public boolean estaEmAlerta() {
        return calcularIndicePressao() >= 80.0;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        if (hostname == null || hostname.isBlank()) {
            throw new IllegalArgumentException("Hostname nao pode ser vazio.");
        }
        this.hostname = hostname.trim();
    }

    public String getAmbiente() {
        return ambiente;
    }

    public void setAmbiente(String ambiente) {
        if (ambiente == null || ambiente.isBlank()) {
            throw new IllegalArgumentException("Ambiente nao pode ser vazio.");
        }
        this.ambiente = ambiente.trim();
    }

    public Double getUsoCpuPercentual() {
        return usoCpuPercentual;
    }

    public void setUsoCpuPercentual(Double usoCpuPercentual) {
        if (usoCpuPercentual == null || usoCpuPercentual < 0.0 || usoCpuPercentual > 100.0) {
            throw new IllegalArgumentException("Uso de CPU deve estar entre 0 e 100.");
        }
        this.usoCpuPercentual = usoCpuPercentual;
    }

    public Double getUsoRamPercentual() {
        return usoRamPercentual;
    }

    public void setUsoRamPercentual(Double usoRamPercentual) {
        if (usoRamPercentual == null || usoRamPercentual < 0.0 || usoRamPercentual > 100.0) {
            throw new IllegalArgumentException("Uso de RAM deve estar entre 0 e 100.");
        }
        this.usoRamPercentual = usoRamPercentual;
    }

    @Override
    public String toString() {
        return "%s[id=%d, hostname=%s, ambiente=%s, cpu=%.1f%%, ram=%.1f%%, pressao=%.1f]".formatted(
                getTipoRecurso(),
                id,
                hostname,
                ambiente,
                usoCpuPercentual,
                usoRamPercentual,
                calcularIndicePressao()
        );
    }
}
