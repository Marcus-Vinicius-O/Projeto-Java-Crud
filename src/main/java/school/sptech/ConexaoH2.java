package school.sptech;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoH2 {

    public static final String URL_PADRAO = "jdbc:h2:./data/telemetria_db;AUTO_SERVER=TRUE";
    public static final String USUARIO_PADRAO = "sa";
    public static final String SENHA_PADRAO = "";

    private final String jdbcUrl;
    private final String usuario;
    private final String senha;

    public ConexaoH2() {
        this(URL_PADRAO, USUARIO_PADRAO, SENHA_PADRAO);
    }

    public ConexaoH2(String jdbcUrl, String usuario, String senha) {
        this.jdbcUrl = jdbcUrl;
        this.usuario = usuario;
        this.senha = senha;
    }

    public Connection obterConexao() throws SQLException {
        Connection conexao = DriverManager.getConnection(jdbcUrl, usuario, senha);
        inicializarSchema(conexao);
        return conexao;
    }

    public void inicializarSchema(Connection conexao) throws SQLException {
        String sql = """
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
                )
                """;
        try (Statement stmt = conexao.createStatement()) {
            stmt.execute(sql);
        }
    }
}