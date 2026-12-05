package poov.modelos;

public enum TipoProcedimento {
    MEDICACAO(0.0),
    EXAME_IMAGEM(35.0),
    CIRURGIA(200.0);
    
    private double taxaInsumosFixa;

    private TipoProcedimento(double taxaInsumosFixa) {
        this.taxaInsumosFixa = taxaInsumosFixa;
    }

    public double getTaxaInsumosFixa() {
        return taxaInsumosFixa;
    }
}
