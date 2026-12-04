public class TerminalEletrico {
    public void energizar(Energizavel item){
        System.out.println("Terminal Elétrico: liberando fluxo de " + item.getPotenciaWatts() + " Watts na tomada.");
    }
}
