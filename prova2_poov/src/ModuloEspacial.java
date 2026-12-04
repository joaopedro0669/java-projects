public abstract class ModuloEspacial {
    private final int codigoNumerico;
    private static int nextCodigoNumerico = 101;
    private final String nome;
    private final double massa;
    protected final double consumoEletricoBase; 

    ModuloEspacial(String nome, double massa, double consumoEletricoBase){
        codigoNumerico = nextCodigoNumerico++;
        this.nome = nome;
        this.massa = massa;
        this.consumoEletricoBase = consumoEletricoBase;
    }

    abstract double calcularConsumoEnergia(double fatorRadiacao);

    public String getNome() {
        return nome;
    }

    @Override
    public String toString() {
        return "codigoNumerico=" + codigoNumerico + "\nnome=" + nome + "\nmassa=" + massa
                + "\nconsumoEletricoBase=" + consumoEletricoBase + "\n";
    }
}
