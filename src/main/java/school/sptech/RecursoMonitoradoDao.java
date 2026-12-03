package school.sptech;

import school.sptech.especialistas.BancoDadosInstancia;
import school.sptech.especialistas.ServidorAplicacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RecursoMonitoradoDao {

    private final ConexaoH2 conexaoH2;

    public RecursoMonitoradoDao(ConexaoH2 conexaoH2) {
        this.conexaoH2 = conexaoH2;
    }

    public RecursoMonitorado inserir(RecursoMonitorado recurso) {
        if (recurso == null) {
            throw new IllegalArgumentException("Recurso nao pode ser nulo.");
        }

        String sql = """
                INSERT INTO recurso_monitorado (
                    tipo_recurso, hostname, ambiente, uso_cpu_percentual, uso_ram_percentual,
                    latencia_p99_ms, threads_ativas, io_wait_percentual, conexoes_ativas
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = conexaoH2.obterConexao();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, recurso.getTipoRecurso());
            ps.setString(2, recurso.getHostname());
            ps.setString(3, recurso.getAmbiente());
            ps.setDouble(4, recurso.getUsoCpuPercentual());
            ps.setDouble(5, recurso.getUsoRamPercentual());

            if (recurso instanceof ServidorAplicacao app) {
                ps.setInt(6, app.getLatenciaP99Ms());
                ps.setInt(7, app.getThreadsAtivas());
                ps.setNull(8, Types.DOUBLE);
                ps.setNull(9, Types.INTEGER);
            } else if (recurso instanceof BancoDadosInstancia db) {
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.INTEGER);
                ps.setDouble(8, db.getIoWaitPercentual());
                ps.setInt(9, db.getConexoesAtivas());
            } else {
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.DOUBLE);
                ps.setNull(9, Types.INTEGER);
            }

            ps.executeUpdate();

            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    recurso.setId(chaves.getInt(1));
                }
            }
            return recurso;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao inserir recurso monitorado no H2.", e);
        }
    }

    public List<RecursoMonitorado> listarTodos() {
        String sql = "SELECT * FROM recurso_monitorado ORDER BY id";
        List<RecursoMonitorado> resultados = new ArrayList<>();

        try (Connection conn = conexaoH2.obterConexao();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultados.add(mapearLinha(rs));
            }
            return resultados;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao listar recursos monitorados no H2.", e);
        }
    }

    public Optional<RecursoMonitorado> buscarPorId(Integer id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = "SELECT * FROM recurso_monitorado WHERE id = ?";

        try (Connection conn = conexaoH2.obterConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearLinha(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar recurso por ID no H2.", e);
        }
    }

    public List<RecursoMonitorado> buscarPorAmbiente(String ambiente) {
        String sql = "SELECT * FROM recurso_monitorado WHERE LOWER(ambiente) = LOWER(?) ORDER BY id";
        List<RecursoMonitorado> resultados = new ArrayList<>();

        try (Connection conn = conexaoH2.obterConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ambiente);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(mapearLinha(rs));
                }
            }
            return resultados;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar recursos por ambiente no H2.", e);
        }
    }

    public boolean atualizar(RecursoMonitorado recurso) {
        if (recurso == null || recurso.getId() == null) {
            throw new IllegalArgumentException("Recurso e ID sao obrigatorios para atualizacao.");
        }

        String sql = """
                UPDATE recurso_monitorado
                   SET hostname = ?,
                       ambiente = ?,
                       uso_cpu_percentual = ?,
                       uso_ram_percentual = ?,
                       latencia_p99_ms = ?,
                       threads_ativas = ?,
                       io_wait_percentual = ?,
                       conexoes_ativas = ?
                 WHERE id = ?
                """;

        try (Connection conn = conexaoH2.obterConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, recurso.getHostname());
            ps.setString(2, recurso.getAmbiente());
            ps.setDouble(3, recurso.getUsoCpuPercentual());
            ps.setDouble(4, recurso.getUsoRamPercentual());

            if (recurso instanceof ServidorAplicacao app) {
                ps.setInt(5, app.getLatenciaP99Ms());
                ps.setInt(6, app.getThreadsAtivas());
                ps.setNull(7, Types.DOUBLE);
                ps.setNull(8, Types.INTEGER);
            } else if (recurso instanceof BancoDadosInstancia db) {
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.INTEGER);
                ps.setDouble(7, db.getIoWaitPercentual());
                ps.setInt(8, db.getConexoesAtivas());
            } else {
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.DOUBLE);
                ps.setNull(8, Types.INTEGER);
            }

            ps.setInt(9, recurso.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao atualizar recurso no H2.", e);
        }
    }

    public boolean excluirPorId(Integer id) {
        if (id == null) {
            return false;
        }

        String sql = "DELETE FROM recurso_monitorado WHERE id = ?";

        try (Connection conn = conexaoH2.obterConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao excluir recurso no H2.", e);
        }
    }

    private RecursoMonitorado mapearLinha(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String tipo = rs.getString("tipo_recurso");
        String hostname = rs.getString("hostname");
        String ambiente = rs.getString("ambiente");
        double cpu = rs.getDouble("uso_cpu_percentual");
        double ram = rs.getDouble("uso_ram_percentual");

        if ("SERVIDOR_APLICACAO".equals(tipo)) {
            int latencia = rs.getInt("latencia_p99_ms");
            int threads = rs.getInt("threads_ativas");
            return new ServidorAplicacao(id, hostname, ambiente, cpu, ram, latencia, threads);
        }

        if ("BANCO_DADOS".equals(tipo)) {
            double ioWait = rs.getDouble("io_wait_percentual");
            int conexoes = rs.getInt("conexoes_ativas");
            return new BancoDadosInstancia(id, hostname, ambiente, cpu, ram, ioWait, conexoes);
        }

        throw new IllegalStateException("Tipo de recurso desconhecido no banco: " + tipo);
    }

    public List<RecursoMonitorado> buscarPorHostname(String hostname) {
        String sql = "SELECT * FROM recurso_monitorado WHERE LOWER(hostname) LIKE LOWER(?) ORDER BY id";
        List<RecursoMonitorado> resultados = new ArrayList<>();

        try (Connection conn = conexaoH2.obterConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + hostname.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(mapearLinha(rs));
                }
            }
            return resultados;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar recursos por hostname no H2.", e);
        }
    }
}