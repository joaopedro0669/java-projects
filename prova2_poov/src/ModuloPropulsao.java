public class ModuloPropulsao extends ModuloEspacial implements Blindavel{
    private final double capacidadeMaximaCombustivel;
    private double quantidadeCombustivelAtual;


    public ModuloPropulsao(String nome, double massa, double consumoEletricoBase, double capacidadeMaximaCombustivel) {
        super(nome, massa, consumoEletricoBase);
        this.capacidadeMaximaCombustivel = capacidadeMaximaCombustivel;
        quantidadeCombustivelAtual = capacidadeMaximaCombustivel;
    }

    void queimarCombustivel(double litros){
        if(litros >= quantidadeCombustivelAtual)
            quantidadeCombustivelAtual = 0;
        else
            quantidadeCombustivelAtual -= litros;
    }

    @Override
    public String ativarBlindagem() {
        return "Isole imediatamente os tanques de combustível!";
    }

    @Override
    double calcularConsumoEnergia(double fatorRadiacao) {
        return consumoEletricoBase * fatorRadiacao + 2.0 * quantidadeCombustivelAtual;
    }

    @Override
    public String toString() {
        return super.toString() + "capacidadeMaximaCombustivel=" + capacidadeMaximaCombustivel
            + "\nquantidadeCombustivelAtual=" + quantidadeCombustivelAtual + "\n";
    }
}
