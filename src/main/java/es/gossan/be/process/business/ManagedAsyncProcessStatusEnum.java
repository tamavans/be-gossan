package es.gossan.be.process.business;

public enum ManagedAsyncProcessStatusEnum {
    /**
     * El proceso está disponible para ejecutarse
     */
    STOPPED,

    /**
     * El proceso se está ejecutado actualmente
     */
    RUNNING,

    /**
     * El proceso ha finalizado
     */
    TERMINATED,

    /**
     * El proceso ha finalizado con error
     */
    ERR;
}
