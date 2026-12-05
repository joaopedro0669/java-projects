package poov.modelos;

public class Animal {
    private Long codigo;
    private String nome;
    private String nomeTutor;
    private String cpfTutor;
    private String contatoTutor;
    private EspeciePorte especiePorte;
    private SituacaoCadastro situacao;

    public Animal() {
        this.situacao = SituacaoCadastro.ATIVO;
    }

    public Animal(String nome, String nomeTutor, String cpfTutor, String contatoTutor, EspeciePorte especiePorte) {
        this.nome = nome;
        this.nomeTutor = nomeTutor;
        this.cpfTutor = cpfTutor;
        this.contatoTutor = contatoTutor;
        this.especiePorte = especiePorte;
        this.situacao = SituacaoCadastro.ATIVO;
    }

    public Animal(Long codigo, String nome, String nomeTutor, String cpfTutor, String contatoTutor,
            EspeciePorte especiePorte, SituacaoCadastro situacao) {
        this.codigo = codigo;
        this.nome = nome;
        this.nomeTutor = nomeTutor;
        this.cpfTutor = cpfTutor;
        this.contatoTutor = contatoTutor;
        this.especiePorte = especiePorte;
        this.situacao = situacao;
    }

    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getNomeTutor() {
        return nomeTutor;
    }

    public void setNomeTutor(String nomeTutor) {
        this.nomeTutor = nomeTutor;
    }

    public String getCpfTutor() {
        return cpfTutor;
    }

    public void setCpfTutor(String cpfTutor) {
        this.cpfTutor = cpfTutor;
    }

    public String getContatoTutor() {
        return contatoTutor;
    }

    public void setContatoTutor(String contatoTutor) {
        this.contatoTutor = contatoTutor;
    }

    public EspeciePorte getEspeciePorte() {
        return especiePorte;
    }

    public void setEspeciePorte(EspeciePorte especiePorte) {
        this.especiePorte = especiePorte;
    }

    public SituacaoCadastro getSituacao() {
        return situacao;
    }

    public void inativar(){
        situacao = SituacaoCadastro.INATIVO;
    }
}
