public enum OrbitaAlvo {
    BAIXA(1.0),
    GEOESTACIONARIA(1.5),
    LUNAR(2.5);

    private double fatorDeRadiacao;

    OrbitaAlvo(double fatorDeRadiacao){
        this.fatorDeRadiacao = fatorDeRadiacao;
    }

    public double getFatorDeRadiacao() {
        return fatorDeRadiacao;
    }
}
