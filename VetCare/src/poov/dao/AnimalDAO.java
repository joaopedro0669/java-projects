package poov.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import java.util.List;

import poov.dao.exception.AcessoBancoException;
import poov.modelos.Animal;
import poov.modelos.EspeciePorte;
import poov.modelos.SituacaoCadastro;

public class AnimalDAO {
    private final Connection conexao;

    public AnimalDAO(Connection conexao) {
        this.conexao = conexao;
    }

    private Animal mapearAnimal(ResultSet rs) throws SQLException{
        return new Animal(rs.getLong("codigo"), rs.getString("nome"), rs.getString("nome_tutor"), rs.getString("cpf_tutor"), rs.getString("contato_tutor"), EspeciePorte.valueOf(rs.getString("especie_porte")), SituacaoCadastro.valueOf(rs.getString("situacao")));
    }
    
    public void cadastrar(Animal animal){
        String sql = "INSERT INTO animal (nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao) VALUES (?, ?, ?, ?, ?, ?)";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            pstmt.setString(1, animal.getNome());
            pstmt.setString(2, animal.getNomeTutor());
            pstmt.setString(3, animal.getCpfTutor());
            pstmt.setString(4, animal.getContatoTutor());
            pstmt.setString(5, animal.getEspeciePorte().name());
            pstmt.setString(6, animal.getSituacao().name());

            if(pstmt.executeUpdate() == 1){
                try(ResultSet rs = pstmt.getGeneratedKeys()){
                    if(rs.next()){
                        animal.setCodigo(rs.getLong("codigo"));
                    }
                    else {
                        throw new AcessoBancoException("Erro ao obter o código gerado para o animal.");
                    }
                }
            }
            else {
                throw new AcessoBancoException("Não foi possível cadastrar o novo animal.");
            }
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao cadastrar novo animal.", ex);
        }
    }

    public boolean alterar(Animal animal){
        String sql = "UPDATE animal SET nome = ?, nome_tutor = ?, cpf_tutor = ?, contato_tutor = ?, especie_porte = ? WHERE codigo = ? AND situacao = 'ATIVO'";
        
        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setString(1, animal.getNome());
            pstmt.setString(2, animal.getNomeTutor());
            pstmt.setString(3, animal.getCpfTutor());
            pstmt.setString(4, animal.getContatoTutor());
            pstmt.setString(5, animal.getEspeciePorte().name());
            pstmt.setLong(6, animal.getCodigo());

            return pstmt.executeUpdate() == 1;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao alterar o animal.", ex);
        }

    }

    public boolean inativar(Animal animal){
        if(animal.getSituacao() == SituacaoCadastro.INATIVO)
            throw new IllegalStateException("Impossível inativar um animal inativo.");
        
        InternacaoDAO idao = new InternacaoDAO(conexao);
        if (idao.pesquisarCODAnimal(animal.getCodigo()) != null)
            throw new IllegalStateException("Não é permitido inativar um animal com internação ativa.");
        
        String sql = "UPDATE animal SET situacao = 'INATIVO' WHERE codigo = ? AND situacao = 'ATIVO'";
        
        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setLong(1, animal.getCodigo());

            return pstmt.executeUpdate() == 1;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao inativar o animal.", ex);
        }
    }

    public Animal pesquisar(Long codigo){
        String sql = "SELECT codigo, nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao FROM animal WHERE codigo = ? AND situacao = 'ATIVO'";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setLong(1, codigo);

            try(ResultSet rs = pstmt.executeQuery()){
                if(rs.next()){
                    return mapearAnimal(rs);
                }
            }
            return null;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar o animal.", ex);
        }
    }

    public Animal pesquisarSemFiltro(Long codigo){
        String sql = "SELECT codigo, nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao FROM animal WHERE codigo = ?";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setLong(1, codigo);

            try(ResultSet rs = pstmt.executeQuery()){
                if(rs.next()){
                    return mapearAnimal(rs);
                }
            }
            return null;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar o animal.", ex);
        }
    }

    public List<Animal> pesquisarPorNome(String nome){
        List<Animal> retorno = new LinkedList<>();
        String sql = "SELECT codigo, nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao FROM animal WHERE nome ILIKE ? AND situacao = 'ATIVO'";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setString(1, "%" + nome + "%");

            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    retorno.add(mapearAnimal(rs));
                }
            }
            return retorno;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar o animal.", ex);
        }
    }

    public List<Animal> pesquisarPorNomeCPFTutor(String nome_cpf){
        List<Animal> retorno = new LinkedList<>();
        String sql = "SELECT codigo, nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao FROM animal WHERE (nome_tutor ILIKE ? OR cpf_tutor ILIKE ?) AND situacao = 'ATIVO'";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setString(1, "%" + nome_cpf + "%");
            pstmt.setString(2, "%" + nome_cpf + "%");
            

            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    retorno.add(mapearAnimal(rs));
                }
            }
            return retorno;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar o animal.", ex);
        }
    }
}
