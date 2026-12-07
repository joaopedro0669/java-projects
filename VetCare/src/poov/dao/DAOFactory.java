package poov.dao;

import java.sql.Connection;
import java.sql.SQLException;

import poov.dao.exception.AcessoBancoException;

public class DAOFactory implements AutoCloseable{
    private Connection conexao = null;

    private void validarConexao(){
        if(conexao == null)
            throw new IllegalStateException("Abra uma conexão, primeiro.");
    }

    public AnimalDAO criarAnimalDAO(){
        validarConexao();
        return new AnimalDAO(conexao);
    }

    public BaiaDAO criarBaiaDAO(){
        validarConexao();
        return new BaiaDAO(conexao);
    }

    public InternacaoDAO criarInternacaoDAO(){
        validarConexao();
        return new InternacaoDAO(conexao);
    }

    public ProcedimentoDAO criarProcedimentoDAO(){
        validarConexao();
        return new ProcedimentoDAO(conexao);
    }

    public void abrirConexao(){
        if(conexao != null)
            throw new IllegalStateException("A conexão já está aberta.");
        conexao = ConexaoFactory.getConexao();
    }

    public void fecharConexao(){
        if(conexao != null){
            try{
                conexao.close();
            }
            catch (SQLException ex){
                throw new AcessoBancoException("Houve uma falha ao tentar fechar o banco.", ex);
            }
            finally{
                conexao = null;
            }
        }
    }

    @Override
    public void close() {
        fecharConexao();
    }

    public void iniciarTransacao(){
        validarConexao();
        try{
            conexao.setAutoCommit(false);
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao desativar Auto Commit para iniciar transação.", ex);
        }
    }

    public void finalizarTransacao() throws SQLException{
        validarConexao();
        if(conexao.getAutoCommit() == false){
            try{
                conexao.commit();
            }
            catch(SQLException ex){
                try{
                    conexao.rollback();
                    throw new AcessoBancoException("Erro ao finalizar transação. Transação abortada.", ex);
                }
                catch(SQLException ex2){
                    throw new AcessoBancoException("Erro ao finalizar transação e erro ao abortar automaticamente a transação.", ex);
                }
            }
            finally{
                conexao.setAutoCommit(true);
            }
        }
    }

    public void abortarTransacao() throws SQLException{
        validarConexao();
        if(conexao.getAutoCommit() == false){
            try{
                conexao.rollback();
                conexao.setAutoCommit(true);
            }
            catch(SQLException ex){
                throw new AcessoBancoException("Erro ao abortar transação.", ex);
            }
        }
    }

    public static void mostrarErro(Throwable ex) {
        System.err.println("=== Erro na Operação ===");
        System.err.println("Mensagem: " + ex.getMessage());
        Throwable causa = (ex instanceof SQLException) ? ex : ex.getCause();
        if (causa instanceof SQLException sqlEx) {
            System.err.println("--- Detalhes do Banco de Dados ---");
            for (Throwable t : sqlEx) {
                if (t instanceof SQLException s) {
                    System.err.println("SQL State  : " + s.getSQLState());
                    System.err.println("Error Code : " + s.getErrorCode());
                    System.err.println("Mensagem BD: " + s.getMessage());
                } else {
                    System.err.println("Causa      : " + t.getMessage());
                }
            }
        }
        ex.printStackTrace(System.err);
    }
}
