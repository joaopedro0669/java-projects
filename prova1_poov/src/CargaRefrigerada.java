public class CargaRefrigerada extends Carga implements Energizavel {
    private final double potenciaMotor;
    private double temperaturaAlvo;

    
    public CargaRefrigerada(String descricao, double peso, double valor, String prioridadeLogistica, double potenciaMotor){
        super(descricao, peso, valor, prioridadeLogistica);
        this.potenciaMotor = potenciaMotor;
        temperaturaAlvo = -18;
    }
    
    public CargaRefrigerada(String descricao, double peso, double valor, String prioridadeLogistica, double potenciaMotor, double temperaturaAlvo){
        super(descricao, peso, valor, prioridadeLogistica);
        this.potenciaMotor = potenciaMotor;
        this.temperaturaAlvo = temperaturaAlvo;
    }

    public double getPotenciaWatts() {
        return potenciaMotor;
    }

    public double getTemperaturaAlvo() {
        return temperaturaAlvo;
    }

    public void setTemperaturaAlvo(double temperaturaAlvo) {
        this.temperaturaAlvo = temperaturaAlvo;
    }

    @Override
    public double calcularValorSeguro() {
        String pl = getPrioridadeLogistica();
        double multiplicador = pl.equals("ECONOMICA") ? 1.0 : pl.equals("EXPRESSA") ? 1.5 : 2.5;

        return getValor() * 0.02 * multiplicador + 0.5 * potenciaMotor;
    }

    @Override
    public void emitirEtiquetaDespacho() {
        super.emitirEtiquetaDespacho();
        System.out.println("potência motor: " + potenciaMotor + " W");
        System.out.println("temperatura alvo atual: " + temperaturaAlvo + " °C");
    }
}
