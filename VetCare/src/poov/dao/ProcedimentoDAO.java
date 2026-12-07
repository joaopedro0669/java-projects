package poov.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

import poov.dao.exception.AcessoBancoException;
import poov.modelos.ProcedimentoRealizado;
import poov.modelos.TipoProcedimento;
import poov.modelos.Internacao;

public class ProcedimentoDAO {
    private final Connection conexao;

    public ProcedimentoDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public Long lancarProcedimento(Long codInternacao, ProcedimentoRealizado procedimento){
        String sql = "INSERT INTO procedimento_realizado (cod_internacao, tipo, descricao, data_hora, valor_base) VALUES (?, ?, ?, ?, ?)";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            pstmt.setLong(1, codInternacao);
            pstmt.setString(2, procedimento.getTipo().name());
            pstmt.setString(3, procedimento.getDescricao());
            pstmt.setObject(4, procedimento.getDataHora());
            pstmt.setDouble(5, procedimento.getValorBase());
            

            if(pstmt.executeUpdate() == 1){
                try(ResultSet rs = pstmt.getGeneratedKeys()){
                    if(rs.next()){
                        return rs.getLong("codigo");
                    }
                    else {
                        throw new AcessoBancoException("Erro ao carregar procedimento na internação.");
                    }
                }
            }
            else {
                throw new AcessoBancoException("Não foi possível cadastrar o novo procedimento.");
            }
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao cadastrar novo procedimento.", ex);
        }
    }

    public void colocarProcedimentosInternacao(Internacao internacao){
        String sql = "SELECT codigo, cod_internacao, tipo, descricao, data_hora, valor_base FROM procedimento_realizado WHERE cod_internacao = ?";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setLong(1, internacao.getCodigo());

            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    internacao.carregarProcedimento(rs.getLong("codigo"), TipoProcedimento.valueOf(rs.getString("tipo")), rs.getString("descricao"), rs.getObject("data_hora", LocalDateTime.class), rs.getDouble("valor_base"));
                }
            }
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar internações.", ex);
        }
    }
}
