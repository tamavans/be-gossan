package es.gossan.be.app.it.avatel.atenea;

public interface RollbackIndexChangeSubscriberAtenea {

    public void rollbackIndexlucene(long origenCliente, long destinoCliente);
}
