import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;


public class RoboDAO {

    private static final String COLUNAS =
            "codigo, nome, tipo, ataque, defesa, energia, vitorias, derrotas, empates, pontos";

    // Inserindo dados
    public void inserir(Robo robo) throws Exception {
        if (existe(robo.getCodigo())) {
            throw new Exception("Código já cadastrado.");
        }

        String sql = "INSERT INTO robo (" + COLUNAS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // posição, valor
            ps.setInt(1, robo.getCodigo());
            ps.setString(2, robo.getNome());
            ps.setString(3, robo.getTipo());
            ps.setInt(4, robo.getAtaque());
            ps.setInt(5, robo.getDefesa());
            ps.setInt(6, robo.getEnergia());
            ps.setInt(7, robo.getVitorias());
            ps.setInt(8, robo.getDerrotas());
            ps.setInt(9, robo.getEmpates());
            ps.setInt(10, robo.getPontos());
            ps.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new Exception("Código já cadastrado.");
        } catch (SQLException e) {
            throw new Exception("Erro ao gravar o robô no banco: " + e.getMessage());
        }
    }

    // Consultar dados
    public boolean existe(int codigo) throws Exception {
        String sql = "SELECT 1 FROM robo WHERE codigo = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new Exception("Erro ao consultar o banco: " + e.getMessage());
        }
    }

    public int contar() throws Exception {
        String sql = "SELECT COUNT(*) FROM robo";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new Exception("Erro ao consultar o banco: " + e.getMessage());
        }
    }

    // null se o código não existir
    public Robo buscarPorCodigo(int codigo) throws Exception {
        String sql = "SELECT " + COLUNAS + " FROM robo WHERE codigo = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarRobo(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new Exception("Erro ao consultar o banco: " + e.getMessage());
        }
    }

    public ArrayList<Robo> listar() throws Exception {
        String sql = "SELECT " + COLUNAS + " FROM robo ORDER BY codigo";
        ArrayList<Robo> robos = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                robos.add(montarRobo(rs));
            }
        } catch (SQLException e) {
            throw new Exception("Erro ao consultar o banco: " + e.getMessage());
        }
        return robos;
    }

    public void atualizar(Robo robo) throws Exception {
        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            atualizarLinha(ps, robo);

        } catch (SQLException e) {
            throw new Exception("Erro ao atualizar o robô no banco: " + e.getMessage());
        }
    }

    public void atualizarCombate(Robo a, Robo b) throws Exception {
        Connection conn = null;
        try {
            conn = Conexao.getConnection();
            conn.setAutoCommit(false);                 

            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
                atualizarLinha(ps, a);
                atualizarLinha(ps, b);
            }

            conn.commit();                             

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();                   
                } catch (SQLException ex) {
                    System.out.println("[LOG] Falha ao executar rollback.");
                }
            }
            throw new Exception("Falha ao gravar o combate (nenhuma alteração foi mantida): " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    System.out.println("[LOG] Falha ao fechar a conexão.");
                }
            }
        }
    }

    public boolean excluir(int codigo) throws Exception {
        String sql = "DELETE FROM robo WHERE codigo = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, codigo);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new Exception("Erro ao excluir o robô: " + e.getMessage());
        }
    }

    // 
    private static final String SQL_UPDATE =
            "UPDATE robo SET energia = ?, vitorias = ?, derrotas = ?, empates = ?, pontos = ? WHERE codigo = ?";

    private void atualizarLinha(PreparedStatement ps, Robo robo) throws Exception {
        ps.setInt(1, robo.getEnergia());
        ps.setInt(2, robo.getVitorias());
        ps.setInt(3, robo.getDerrotas());
        ps.setInt(4, robo.getEmpates());
        ps.setInt(5, robo.getPontos());
        ps.setInt(6, robo.getCodigo());

        if (ps.executeUpdate() == 0) {
            throw new Exception("Robô de código " + robo.getCodigo() + " não encontrado no banco.");
        }
    }

    private Robo montarRobo(ResultSet rs) throws Exception {
        int codigo = rs.getInt("codigo");
        String nome = rs.getString("nome");
        String tipo = rs.getString("tipo");
        int ataque = rs.getInt("ataque");
        int defesa = rs.getInt("defesa");
        int energia = rs.getInt("energia");
        int vitorias = rs.getInt("vitorias");
        int derrotas = rs.getInt("derrotas");
        int empates = rs.getInt("empates");
        int pontos = rs.getInt("pontos");

        if (tipo.equals("Ofensivo")) {
            return new RoboOfensivo(codigo, nome, ataque, defesa, energia, vitorias, derrotas, empates, pontos);
        } else if (tipo.equals("Defensivo")) {
            return new RoboDefensivo(codigo, nome, ataque, defesa, energia, vitorias, derrotas, empates, pontos);
        } else if (tipo.equals("Equilibrado")) {
            return new RoboEquilibrado(codigo, nome, ataque, defesa, energia, vitorias, derrotas, empates, pontos);
        } else {
            throw new Exception("Tipo de robô desconhecido no banco: " + tipo);
        }
    }
}
