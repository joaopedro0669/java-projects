import java.util.LinkedList;
import java.util.List;

public class CargaQuimicaPerigosa extends Carga implements ControlavelVigilancia {
    private final int codigoRiscoONU;
    private List<String> equipamentosProtecao = new LinkedList<>();

    public CargaQuimicaPerigosa(String descricao, double peso, double valor, String prioridadeLogistica, int codigoRiscoONU) {
        super(descricao, peso, valor, prioridadeLogistica);
        this.codigoRiscoONU = codigoRiscoONU;
    }
    
    public int getCodigoRiscoONU() {
        return codigoRiscoONU;
    }

    public String getEquipamentosProtecao() {
        String ep = "";
        for(String s : equipamentosProtecao){
            if(!ep.equals(""))
                ep += ", ";
            ep += s;
        }
        return ep;
    }

    public void adicionarNovoEquipamentoProtecao(String novoEquipamentoProtecao) {
        equipamentosProtecao.add(novoEquipamentoProtecao);
    }

    @Override
    public double calcularValorSeguro() {
        String pl = getPrioridadeLogistica();
        double multiplicador = pl.equals("ECONOMICA") ? 1.0 : pl.equals("EXPRESSA") ? 1.5 : 2.5;

        return getValor() * 0.05 * multiplicador + 150;
    }

    @Override
    public void emitirEtiquetaDespacho() {
        super.emitirEtiquetaDespacho();
        System.out.println("código de risco da ONU: " + codigoRiscoONU);
        System.out.println("equipamentos de proteção individual: " + getEquipamentosProtecao());
    }

    @Override
    public String emitirProtocoloContencao() {
        String pc = "Isole a área devido ao código de risco da ONU " + codigoRiscoONU + "!\nEquipamentos de proteção individuais: " + getEquipamentosProtecao();
        return pc;
    }
}
