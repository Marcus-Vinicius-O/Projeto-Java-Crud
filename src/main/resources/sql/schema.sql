CREATE TABLE IF NOT EXISTS recurso_monitorado (
                                                  id INT AUTO_INCREMENT PRIMARY KEY,
                                                  tipo_recurso VARCHAR(40) NOT NULL,
    hostname VARCHAR(120) NOT NULL,
    ambiente VARCHAR(60) NOT NULL,
    uso_cpu_percentual DOUBLE NOT NULL,
    uso_ram_percentual DOUBLE NOT NULL,
    latencia_p99_ms INT,
    threads_ativas INT,
    io_wait_percentual DOUBLE,
    conexoes_ativas INT
    );