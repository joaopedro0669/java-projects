public class ModuloLaboratorio extends ModuloEspacial {
    private int quantidadeExperimentosAtivos;
    private final int nivelBiosseguranca;

    public ModuloLaboratorio(String nome, double massa, double consumoEletricoBase, int quantidadeExperimentosAtivos,
            int nivelBiosseguranca) {
        super(nome, massa, consumoEletricoBase);
        this.quantidadeExperimentosAtivos = quantidadeExperimentosAtivos;
        this.nivelBiosseguranca = nivelBiosseguranca;
    }

    public ModuloLaboratorio(String nome, double massa, double consumoEletricoBase, int quantidadeExperimentosAtivos) {
        super(nome, massa, consumoEletricoBase);
        this.quantidadeExperimentosAtivos = quantidadeExperimentosAtivos;
        nivelBiosseguranca = 1;
    }

    public void setQuantidadeExperimentosAtivos(int quantidadeExperimentosAtivos) {
        this.quantidadeExperimentosAtivos = quantidadeExperimentosAtivos;
    }

    @Override
    double calcularConsumoEnergia(double fatorRadiacao) {
        return consumoEletricoBase * fatorRadiacao + 150 * quantidadeExperimentosAtivos;
    }

    @Override
    public String toString() {
        return super.toString() + "quantidadeExperimentosAtivos=" + quantidadeExperimentosAtivos
            + "\nnivelBiosseguranca=" + nivelBiosseguranca + "\n";
    }
}
