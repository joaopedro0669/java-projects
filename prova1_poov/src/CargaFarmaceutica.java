public class CargaFarmaceutica extends CargaRefrigerada implements ControlavelVigilancia {
    private final String codigoRegistroANVISA;

    public CargaFarmaceutica(String descricao, double peso, double valor, String prioridadeLogistica,
        double potenciaMotor, String codigoRegistroANVISA) {
            super(descricao, peso, valor, prioridadeLogistica, potenciaMotor);
            this.codigoRegistroANVISA = codigoRegistroANVISA;
        }
        
    public CargaFarmaceutica(String descricao, double peso, double valor, String prioridadeLogistica,
        double potenciaMotor, double temperaturaAlvo, String codigoRegistroANVISA) {
            super(descricao, peso, valor, prioridadeLogistica, potenciaMotor, temperaturaAlvo);
            this.codigoRegistroANVISA = codigoRegistroANVISA;
        }
        
    public String getCodigoRegistroANVISA() {
        return codigoRegistroANVISA;
    }

    @Override
    public double calcularValorSeguro() {
        return super.calcularValorSeguro() + 1200;
    }

    @Override
    public void emitirEtiquetaDespacho() {
        super.emitirEtiquetaDespacho();
        System.out.println("código de registro ANVISA: " + codigoRegistroANVISA);
    }

    @Override
    public String emitirProtocoloContencao() {
        String pc = "Isole em câmara fria do lote referente ao número de registro da ANVISA " + codigoRegistroANVISA + "!";
        return pc;
    }
}
