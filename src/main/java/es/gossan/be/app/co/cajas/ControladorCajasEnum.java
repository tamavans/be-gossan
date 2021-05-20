package es.gossan.be.app.co.cajas;

import java.util.Hashtable;
import java.util.Map;

/**
 * Controla el bloqueo de una caja, una caja está bloqueada si está en el mapa y el tiempo de bloqueo no ha superado el tiemout.
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum ControladorCajasEnum {
    instance;

    // tiempo en milisegundos mili - seg - min
    private final long TIME_OUT = 1000 * 60 * 10;

    private Map<Long, Long> cajasBloqueadas;

    private ControladorCajasEnum() {
        cajasBloqueadas = new Hashtable<Long, Long>();
    }

    public synchronized boolean bloquearCaja(Long codCaja) {
        if (codCaja != null) {
            Long time = cajasBloqueadas.get(codCaja);
            if (time == null || time + TIME_OUT - System.currentTimeMillis() < 0) {
                cajasBloqueadas.put(codCaja, System.currentTimeMillis());
                return true;
            }
        }
        return false;
    }

    public void liberarCaja(Long codCaja) {
        if (codCaja != null) {
            cajasBloqueadas.remove(codCaja);
        }
    }

    public boolean estaBloqueada(Long codCaja) {
        if (codCaja != null) {
            Long time = cajasBloqueadas.get(codCaja);
            if (time == null || time + TIME_OUT - System.currentTimeMillis() < 0) {
                return false;
            }
        } else {
            return false;
        }
        return true;
    }
}