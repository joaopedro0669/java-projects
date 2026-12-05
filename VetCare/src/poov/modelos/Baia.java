package poov.modelos;

public class Baia {
    private Long codigo;
    private String identificacao;
    private TipoBaia tipo;
    private boolean ocupada;
    private SituacaoCadastro situacao;
    
    public Baia() {
        this.ocupada = false;
        this.situacao = SituacaoCadastro.ATIVO;
    }

    public Baia(String identificacao, TipoBaia tipo) {
        this.identificacao = identificacao;
        this.tipo = tipo;
        this.ocupada = false;
        this.situacao = SituacaoCadastro.ATIVO;
    }

    public Baia(Long codigo, String identificacao, TipoBaia tipo) {
        this.codigo = codigo;
        this.identificacao = identificacao;
        this.tipo = tipo;
        this.ocupada = false;
        this.situacao = SituacaoCadastro.ATIVO;
    }

    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public void setIdentificacao(String identificacao) {
        this.identificacao = identificacao;
    }

    public TipoBaia getTipo() {
        return tipo;
    }

    public void setTipo(TipoBaia tipo) {
        this.tipo = tipo;
    }

    public boolean isOcupada() {
        return ocupada;
    }

    public SituacaoCadastro getSituacao() {
        return situacao;
    }

    public void ocupar(){
        ocupada = true;
    }

    public void liberar(){
        ocupada = false;
    }

    public void inativar(){
        situacao = SituacaoCadastro.INATIVO;
    }
}
