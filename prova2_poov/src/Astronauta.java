public class Astronauta {
    private final String matricula;
    private final String nome;
    private int quantidadeHorasVoo;
    
    public Astronauta(String matricula, String nome, int quantidadeHorasVoo) {
        this.matricula = matricula;
        this.nome = nome;
        this.quantidadeHorasVoo = quantidadeHorasVoo;
    }

    @Override
    public String toString() {
        return "matricula=" + matricula + "\nnome=" + nome + "\nquantidadeHorasVoo=" + quantidadeHorasVoo
                + "\n";
    }
}
