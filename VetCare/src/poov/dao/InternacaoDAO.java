package poov.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedList;
import java.util.List;

import poov.dao.exception.AcessoBancoException;
import poov.modelos.Internacao;
import poov.modelos.StatusInternacao;

public class InternacaoDAO {
    private final Connection conexao;

    private Internacao mapearInternacao(ResultSet rs, AnimalDAO adao, BaiaDAO bdao, boolean detalhar) throws SQLException{
        Internacao internacao = new Internacao(rs.getLong("codigo"), adao.pesquisarSemFiltro(rs.getLong("cod_animal")), bdao.pesquisarSemFiltro(rs.getLong("cod_baia")), rs.getString("veterinario_responsavel"),
            rs.getObject("data_entrada", LocalDate.class), rs.getObject("hora_entrada", LocalTime.class), rs.getObject("data_saida", LocalDate.class), rs.getObject("hora_saida", LocalTime.class),
            StatusInternacao.valueOf(rs.getString("status")), rs.getDouble("valor_total_faturado"));
        
        if(detalhar){
            ProcedimentoDAO pdao = new ProcedimentoDAO(conexao);
            pdao.colocarProcedimentosInternacao(internacao);
        }

        return internacao;
    }

    public InternacaoDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void abrirInternacao(Internacao internacao){
        if(internacao.getBaia().isOcupada() == true)
            throw new IllegalStateException("Não é permitido ocupar baias ocupadas.");
        else if(pesquisarCODAnimal(internacao.getAnimal().getCodigo()) != null)
            throw new IllegalStateException("Não é permitido internar um animal já internado.");

        String sql = "INSERT INTO internacao (cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada) VALUES (?, ?, ?, ?, ?)";
        try(PreparedStatement pstmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            pstmt.setLong(1, internacao.getAnimal().getCodigo());
            pstmt.setLong(2, internacao.getBaia().getCodigo());
            pstmt.setString(3, internacao.getVeterinarioResponsavel());
            pstmt.setObject(4, internacao.getDataEntrada());
            pstmt.setObject(5, internacao.getHoraEntrada());
            
            

            if(pstmt.executeUpdate() == 1){
                try(ResultSet rs = pstmt.getGeneratedKeys()){
                    if(rs.next()){
                        internacao.setCodigo(rs.getLong("codigo"));
                    }
                    else {
                        throw new AcessoBancoException("Erro ao obter o código gerado para a internação.");
                    }
                    BaiaDAO bdao = new BaiaDAO(conexao);
                    bdao.ocupar(internacao.getBaia());
                }
            }
            else {
                throw new AcessoBancoException("Não foi possível cadastrar a nova internação.");
            }
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao cadastrar nova internação.", ex);
        }
    }

    public boolean encerrarInternacao(Internacao internacao){

        String sql = "UPDATE internacao SET status = ?, data_saida = ?, hora_saida = ?, valor_total_faturado = ? WHERE codigo = ?";
        
        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setString(1, internacao.getStatus().name());
            pstmt.setObject(2, internacao.getDataSaida());
            pstmt.setObject(3, internacao.getHoraSaida());
            pstmt.setDouble(4, internacao.getValorTotalFaturado());
            pstmt.setLong(5, internacao.getCodigo());
            

            if(pstmt.executeUpdate() == 1){
                BaiaDAO bdao = new BaiaDAO(conexao);
                bdao.desocupar(internacao.getBaia());

                return true;
            }
            else
                return false;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao encerrar internação.", ex);
        }
    }

    public Internacao pesquisar(Long codigo){
        AnimalDAO adao = new AnimalDAO(conexao);
        BaiaDAO bdao = new BaiaDAO(conexao);
        String sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE codigo = ?";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setLong(1, codigo);
            
            try(ResultSet rs = pstmt.executeQuery()){
                if(rs.next()){
                    return mapearInternacao(rs, adao, bdao, true);
                }
            }
            return null;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar a internação.", ex);
        }
    }

    public Internacao pesquisarCODAnimal(Long codigo){
        AnimalDAO adao = new AnimalDAO(conexao);
        BaiaDAO bdao = new BaiaDAO(conexao);
        String sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE cod_animal = ? AND status = 'ATIVA'";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setLong(1, codigo);
            
            try(ResultSet rs = pstmt.executeQuery()){
                if(rs.next()){
                    return mapearInternacao(rs, adao, bdao, true);
                }
            }
            return null;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar a internação.", ex);
        }
    }

    public List<Internacao> pesquisarPorAnimalCPFNomeTutor(String texto){
        List<Internacao> retorno = new LinkedList<>();
        AnimalDAO adao = new AnimalDAO(conexao);
        BaiaDAO bdao = new BaiaDAO(conexao);
        String sql = "SELECT internacao.codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao INNER JOIN animal on internacao.cod_animal = animal.codigo INNER JOIN baia on internacao.cod_baia = baia.codigo WHERE (internacao.codigo = ? OR animal.nome ILIKE ? OR animal.cpf_tutor ILIKE ? OR animal.nome_tutor ILIKE ?)";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            try {
                pstmt.setLong(1, Long.parseLong(texto));
            }
            catch(NumberFormatException ex){
                pstmt.setLong(1, 0);
            }
            pstmt.setString(2, "%" + texto + "%");
            pstmt.setString(3, "%" + texto + "%");
            pstmt.setString(4, "%" + texto + "%");
            
            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    retorno.add(mapearInternacao(rs, adao, bdao, true));
                }
            }
            return retorno;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar a internação.", ex);
        }
    }

    public List<Internacao> pesquisarPorPeriodoDataEntrada(LocalDate l1, LocalDate l2){
        List<Internacao> retorno = new LinkedList<>();
        AnimalDAO adao = new AnimalDAO(conexao);
        BaiaDAO bdao = new BaiaDAO(conexao);
        String sql = "";
        int opcao = 0;
        if(l1 == null && l2 == null){
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao";
            opcao = 1;
        }
        else if(l1 == null){
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE data_entrada <= ?";
            opcao = 2;
        }
        else if(l2 == null){
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE data_entrada >= ?";
            opcao = 3;
        }
        else{
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE data_entrada >= ? AND data_entrada <= ?";
            opcao = 4;
        }

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            if(opcao == 2){
                pstmt.setObject(1, l2);
            }
            else if(opcao == 3){
                pstmt.setObject(1, l1);
            }
            else if(opcao == 4){
                pstmt.setObject(1, l1);
                pstmt.setObject(2, l2);
            }
            
            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    retorno.add(mapearInternacao(rs, adao, bdao, true));
                }
            }
            return retorno;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar a internação.", ex);
        }
    }

    public List<Internacao> pesquisarPorPeriodoDataSaida(LocalDate l1, LocalDate l2){
        List<Internacao> retorno = new LinkedList<>();
        AnimalDAO adao = new AnimalDAO(conexao);
        BaiaDAO bdao = new BaiaDAO(conexao);
        String sql = "";
        int opcao = 0;
        if(l1 == null && l2 == null){
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao";
            opcao = 1;
        }
        else if(l1 == null){
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE data_saida <= ?";
            opcao = 2;
        }
        else if(l2 == null){
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE data_saida >= ?";
            opcao = 3;
        }
        else{
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE data_saida >= ? AND data_saida <= ?";
            opcao = 4;
        }

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            if(opcao == 2){
                pstmt.setObject(1, l2);
            }
            else if(opcao == 3){
                pstmt.setObject(1, l1);
            }
            else if(opcao == 4){
                pstmt.setObject(1, l1);
                pstmt.setObject(2, l2);
            }
            
            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    retorno.add(mapearInternacao(rs, adao, bdao, true));
                }
            }
            return retorno;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar a internação.", ex);
        }
    }

    public List<Internacao> pesquisarTodasAtivas(){
        List<Internacao> retorno = new LinkedList<>();
        AnimalDAO adao = new AnimalDAO(conexao);
        BaiaDAO bdao = new BaiaDAO(conexao);
        String sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE status = 'ATIVA'";
            

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            
            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    retorno.add(mapearInternacao(rs, adao, bdao, true));
                }
            }
            return retorno;
        }
        catch(SQLException ex){
            throw new AcessoBancoException("Erro ao pesquisar a internação.", ex);
        }
    }
}
