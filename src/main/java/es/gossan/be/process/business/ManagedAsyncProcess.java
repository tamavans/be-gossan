package es.gossan.be.process.business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import com.google.common.util.concurrent.AtomicDouble;

import es.gossan.kernel.core.exceptions.ApiException;

/**
 * Clase abstracta para la ejecución de procesos asíncronos gestionados.<br>
 * Permite gestionar múltiples procesos concurrentes, almacenando su estado en {@code contextApp}, lo que permite a diferentes instancias del API REST
 * consultar su progreso y controlarlo.
 *
 * @param <E>
 *            Tipo de los elementos que serán procesados.
 */
public abstract class ManagedAsyncProcess<E> {

    private static final ConcurrentHashMap<String, AtomicReference<ManagedAsyncProcessStatusEnum>> status = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, AtomicBoolean> stopRequest = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, AtomicDouble> percentageProcessed = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, List<Object>> failedItems = new ConcurrentHashMap<>();

    private final String applicationId;

    /**
     * Constructor de la clase.
     *
     * @param applicationId
     *            Identificador único del proceso.
     */
    ManagedAsyncProcess(String applicationId) {
        this.applicationId = Objects.requireNonNull(applicationId, "applicationId no puede ser nulo");

        status.computeIfAbsent(applicationId, k -> new AtomicReference<>(ManagedAsyncProcessStatusEnum.STOPPED));
        stopRequest.computeIfAbsent(applicationId, k -> new AtomicBoolean(false));
        percentageProcessed.computeIfAbsent(applicationId, k -> new AtomicDouble(0));
        failedItems.computeIfAbsent(applicationId, k -> Collections.synchronizedList(new ArrayList<>()));
    }

    /**
     * Inicia el proceso en segundo plano, iterando sobre la lista de elementos proporcionada.
     *
     * @param items
     *            Lista de elementos a procesar.
     * @throws ApiException
     */
    public void start(List<E> items) throws ApiException {
        if (!canStart()) {
            throw new ApiException("El proceso ya está en ejecución");
        }

        try {
            resetProcessState();

            long processedItems = 0;

            for (E item : items) {
                if (isStopRequested()) {
                    break;
                }

                try {
                    processItem(item);
                } catch (Exception e) {
                    addFailedItem(item);
                }

                processedItems++;

                setPercentageProcessed(((double) (processedItems * 100)) / items.size());
            }
        } finally {
            markAsTerminate();
        }
    }

    /**
     * Método abstracto que debe ser implementado para definir cómo se procesa cada elemento.
     *
     * @param item
     *            Elemento a procesar.
     */
    public abstract void processItem(E item);

    /**
     * Detiene el proceso en segundo plano.
     */
    public void stop() {
        setStopRequest(true);
    }

    /**
     * Indica si el proceso ha recibido una señal de parada.
     *
     * @return {@code true} si el proceso debe detenerse, {@code false} en caso contrario.
     */
    public boolean isStopRequested() {
        return stopRequest.get(applicationId).get();
    }

    /**
     * Establece si el proceso debe detenerse.
     *
     * @param value
     *            {@code true} para indicar que debe detenerse, {@code false} en caso contrario.
     */
    private void setStopRequest(boolean value) {
        stopRequest.get(applicationId).set(value);
    }

    /**
     * Indica si el proceso está en ejecución.
     *
     * @return {@code true} si el proceso está en ejecución, {@code false} en caso contrario.
     */
    public ManagedAsyncProcessStatusEnum status() {
        return status.get(applicationId).get();
    }

    /**
     * Verifica si el proceso ya está en ejecución. Si no está en ejecución, lo marca como activo.
     *
     * @return {@code true} si el proceso puede iniciar, {@code false} si ya estaba en ejecución.
     */
    private boolean canStart() {
        return status.get(applicationId).compareAndSet(ManagedAsyncProcessStatusEnum.STOPPED, ManagedAsyncProcessStatusEnum.RUNNING);
    }

    /**
     * Marca el proceso como finalizado.
     */
    private void markAsTerminate() {
        status.get(applicationId).set(ManagedAsyncProcessStatusEnum.TERMINATED);
    }

    /**
     * Establece el número de elementos procesados.
     *
     * @param value
     *            Número de elementos procesados.
     */
    private void setPercentageProcessed(double value) {
        percentageProcessed.get(applicationId).set(value);
    }

    /**
     * Obtiene el número de elementos procesados por el proceso.
     *
     * @return Número de elementos procesados.
     */
    public double getPercentageProcessed() {
        return percentageProcessed.get(applicationId).get();
    }

    /**
     * Agrega un ítem a la lista de ítems no procesados.
     *
     * @param item
     *            Ítem que no pudo procesarse.
     */
    private void addFailedItem(E item) {
        failedItems.get(applicationId).add(item);
    }

    /**
     * Obtiene la lista de ítems que no pudieron procesarse.
     *
     * @return Lista de ítems no procesados.
     */
    @SuppressWarnings("unchecked")
    public List<E> getFailedItems() {
        return Collections.unmodifiableList((List<E>) failedItems.get(applicationId));
    }

    /**
     * Limpia la lista de ítems no procesados.
     */
    private void clearFailedItems() {
        failedItems.get(applicationId).clear();
    }

    /**
     * Resetea el estado del proceso antes de comenzar.
     */
    private void resetProcessState() {
        setStopRequest(false);
        setPercentageProcessed(0);
        clearFailedItems();
    }

    public void resetStatus() throws ApiException {
        if (status.get(applicationId).compareAndSet(ManagedAsyncProcessStatusEnum.TERMINATED, ManagedAsyncProcessStatusEnum.STOPPED)) {
            resetProcessState();
        } else {
            throw new ApiException(String.format("El proceso no está en estado %s", ManagedAsyncProcessStatusEnum.TERMINATED));
        }
    }
}
