import java.util.LinkedList;
import java.util.List;

public class App {
    public static void main(String[] args) throws Exception {
        //a
        CargaRefrigerada cr = new CargaRefrigerada("Carga refrigerada", 10, 50, "ECONOMICA", 100);
        CargaFarmaceutica cf = new CargaFarmaceutica("Carga farmaceutica", 10, 50, "expressa", 30, -10, "Dacuebinha123");
        CargaQuimicaPerigosa cqp = new CargaQuimicaPerigosa("Carga quimica perigosa (Perigoso demaaais)", 5, 0, "Critica", 666);

        
        //b
        cr.carimbarNovoPorto("Rolândia");
        cr.carimbarNovoPorto("Tilambuco");
        cf.carimbarNovoPorto("Uberland");
        cf.carimbarNovoPorto("null");
        cqp.carimbarNovoPorto("Porto Inseguro");
        cqp.carimbarNovoPorto("Porto Não Alegre");
        cqp.adicionarNovoEquipamentoProtecao("Luva de pedreiro");
        cqp.adicionarNovoEquipamentoProtecao("Máscara de COVID");
        cr.setTemperaturaAlvo(-273.15);
        
        // cr.emitirEtiquetaDespacho();
        // cf.emitirEtiquetaDespacho();
        // cqp.emitirEtiquetaDespacho();
        
        //c
        List<Carga> cargas = new LinkedList<>();
        cargas.add(cr);
        cargas.add(cf);
        cargas.add(cqp);
        
        double segurosTotais = 0;
        for(Carga c : cargas){
            c.emitirEtiquetaDespacho();
            System.out.println("");
            System.out.println("Seu seguro: " + c.calcularValorSeguro() + " reais.");
            System.out.println("\n\n");
            segurosTotais += c.calcularValorSeguro();
        }
        System.out.println("Seguros totais: " + segurosTotais + " reais.");
        System.out.println("\n\n");

        //d
        TerminalEletrico te = new TerminalEletrico();
        InspetoriaSanitaria is = new InspetoriaSanitaria();

        te.energizar(cr);
        te.energizar(cf);
        is.auditarCargaCritica(cf);
        is.auditarCargaCritica(cqp);
        
    }
}
