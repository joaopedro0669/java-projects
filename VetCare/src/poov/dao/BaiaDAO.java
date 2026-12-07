package poov.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import java.util.List;

import poov.dao.exception.AcessoBancoException;
import poov.modelos.Baia;
import poov.modelos.SituacaoCadastro;
import poov.modelos.TipoBaia;

public class BaiaDAO {
    private final Connection conexao;

    public BaiaDAO(Connection conexao) {
        this.conexao = conexao;
    }

    private Baia mapearBaia(ResultSet rs) throws SQLException{
        return new Baia(rs.getLong("codigo"), rs.getString("identificacao"), TipoBaia.valueOf(rs.getString("tipo")), rs.getBoolean("ocupada"), SituacaoCadastro.valueOf(rs.getString("situacao")));
    }
    
    public void cadastrar(Baia baia){
        String sql = "INSERT INTO baia (identificacao, tipo) VALUES (?, ?)";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            pstmt.setString(1, baia.getIdentificacao());
            pstmt.setString(2, baia.getTipo().name());

            if(pstmt.executeUpdate() == 1){
                try(ResultSet rs = pstmt.getGeneratedKeys()){
                    if(rs.next()){
                        baia.setCodigo(rs.getLong("codigo"));
                    }
                    else {
                        throw new AcessoBancoException("Erro ao obter o código gerado para a baia.");
                    }
                }
            }
            else {
                throw new AcessoBancoException("Não foi possível cadastrar a nova baia.");
            }
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao cadastrar nova baia.", ex);
        }
    }

    public boolean alterar(Baia baia){
        String sql = "UPDATE baia SET identificacao = ?, tipo = ? WHERE codigo = ? AND situacao = 'ATIVO'";
        
        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setString(1, baia.getIdentificacao());
            pstmt.setString(2, baia.getTipo().name());
            pstmt.setLong(3, baia.getCodigo());

            return pstmt.executeUpdate() == 1;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao alterar a baia.", ex);
        }

    }

    public boolean inativar(Baia baia){
        if(baia.isOcupada() == true)
            throw new IllegalStateException("Não é permitido inativar baias ocupadas.");

        String sql = "UPDATE baia SET situacao = 'INATIVO' WHERE codigo = ? AND ocupada = false AND situacao = 'ATIVO'";
        
        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setLong(1, baia.getCodigo());

            return pstmt.executeUpdate() == 1;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao inativar a baia.", ex);
        }
    }

    public boolean ocupar(Baia baia){
        if(baia.isOcupada() == true)
            throw new IllegalStateException("Não é permitido ocupar baias ocupadas.");

        String sql = "UPDATE baia SET ocupada = true WHERE codigo = ? AND ocupada = false AND situacao = 'ATIVO'";
        
        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setLong(1, baia.getCodigo());

            return pstmt.executeUpdate() == 1;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao ocupar a baia.", ex);
        }
    }

    public boolean desocupar(Baia baia){

        String sql = "UPDATE baia SET ocupada = false WHERE codigo = ? AND ocupada = true AND situacao = 'ATIVO'";
        
        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setLong(1, baia.getCodigo());

            return pstmt.executeUpdate() == 1;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao desocupar a baia.", ex);
        }
    }

    public Baia pesquisar(Long codigo){
        String sql = "SELECT codigo, identificacao, tipo, ocupada, situacao FROM baia WHERE codigo = ? AND situacao = 'ATIVO'";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setLong(1, codigo);

            try(ResultSet rs = pstmt.executeQuery()){
                if(rs.next()){
                    return mapearBaia(rs);
                }
            }
            return null;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar a baia.", ex);
        }
    }

    public Baia pesquisarSemFiltro(Long codigo){
        String sql = "SELECT codigo, identificacao, tipo, ocupada, situacao FROM baia WHERE codigo = ?";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setLong(1, codigo);

            try(ResultSet rs = pstmt.executeQuery()){
                if(rs.next()){
                    return mapearBaia(rs);
                }
            }
            return null;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar a baia.", ex);
        }
    }

    public List<Baia> pesquisarPorIdentificacao(String identificacao){
        List<Baia> retorno = new LinkedList<>();
        String sql = "SELECT codigo, identificacao, tipo, ocupada, situacao FROM baia WHERE identificacao ILIKE ? AND situacao = 'ATIVO'";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setString(1, "%" + identificacao + "%");

            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    retorno.add(mapearBaia(rs));
                }
            }
            return retorno;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar a baia.", ex);
        }
    }

    public List<Baia> pesquisarLivrePorTipo(TipoBaia tipo){
        List<Baia> retorno = new LinkedList<>();
        String sql = "SELECT codigo, identificacao, tipo, ocupada, situacao FROM baia WHERE tipo = ? AND ocupada = false AND situacao = 'ATIVO'";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setString(1, tipo.name());
            

            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    retorno.add(mapearBaia(rs));
                }
            }
            return retorno;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar a baia.", ex);
        }
    }
}
