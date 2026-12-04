public class ControladorEmergencia {
    void acionarProtocoloTempestade(Blindavel moduloBlindavel){
        System.out.println("[ALERTA SOLAR]\n" + moduloBlindavel.ativarBlindagem());
    }
}
