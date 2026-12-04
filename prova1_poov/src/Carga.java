import java.util.LinkedList;
import java.util.List;

public class Carga {
    private final int id;
    private static int nextID = 1001;
    private String descricao;
    private double peso;
    private double valor;
    private final PrioridadeLogistica prioridadeLogistica; 
    private List<String> historicoRastreio = new LinkedList<>();

    

    public Carga(String descricao, double peso, double valor, String prioridadeLogistica) {
        id = nextID++;

        this.descricao = descricao;

        this.peso = (peso < 0) ? 0 : peso;

        this.valor = (valor < 0) ? 0 : valor;

        prioridadeLogistica = prioridadeLogistica.trim().toUpperCase();
        PrioridadeLogistica pl = (prioridadeLogistica.equals("EXPRESSA")) ? PrioridadeLogistica.EXPRESSA : (prioridadeLogistica.equals("CRITICA")) ? PrioridadeLogistica.CRITICA : PrioridadeLogistica.ECONOMICA; 
        this.prioridadeLogistica = pl;
    }

    public int getId() {
        return id;
    }
    
    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = (peso < 0) ? 0 : peso;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = (valor < 0) ? 0 : valor;
    }

    public String getPrioridadeLogistica() {
        String pl = (prioridadeLogistica == PrioridadeLogistica.ECONOMICA) ? "ECONOMICA" : (prioridadeLogistica == PrioridadeLogistica.EXPRESSA) ? "EXPRESSA" : "CRITICA";
        return pl;
    }

    public String getHistoricoRastreio() {
        String hr = "";
        for(String s : historicoRastreio){
            if(!hr.equals(""))
                hr += ", ";
            hr += s;
        }
        return hr;
    }
    
    public void carimbarNovoPorto(String novoPorto) {
        historicoRastreio.add(novoPorto);
    }

    public double calcularValorSeguro(){
        return -1.0;
    }

    public void emitirEtiquetaDespacho(){
        System.out.println("id: " + id);
        System.out.println("descricao: " + descricao);
        System.out.println("peso: " + peso + " kg");
        System.out.printf("valor: R$%.2f\n", valor);
        System.out.println("prioridade logística: " + getPrioridadeLogistica());
        System.out.println("histórico de rastreio: " + getHistoricoRastreio());
        System.out.printf("valor seguro pontuário: R$%.2f\n", calcularValorSeguro());
    }
}
