package es.gossan.be.process.business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.util.concurrent.AtomicDouble;

import es.gossan.common.process.business.ManagedAsyncProcessStatusEnum;
import es.gossan.common.process.dto.ManagedAsyncProcessDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

/**
 * Clase abstracta para la ejecución de procesos asíncronos gestionados.<br>
 * Permite gestionar múltiples procesos concurrentes.
 * 
 * @param <C>
 *            Parámetros para obtener los datos a procesar.
 * @param <V>
 *            Valores que utilizaremos al procesar los datos.
 * @param <I>
 *            Tipo de los elementos que serán procesados.
 * @param <P>
 *            Tipo de los elementos que se han procesado.
 * @param <F>
 *            Tipo de los elementos que han generado un fallo.
 */

public abstract class ManagedAsyncProcess<C, V, I, P, F> {

    private static final Logger logger = LoggerFactory.getLogger(ManagedAsyncProcess.class);

    private static final ConcurrentHashMap<String, AtomicReference<ManagedAsyncProcessStatusEnum>> status = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, AtomicBoolean> stopRequest = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, AtomicDouble> percentageProcessed = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, List<Object>> failedItems = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, List<Object>> processedItems = new ConcurrentHashMap<>();

    private static final int DEFAULT_DELAY = 100;

    private final String applicationId;
    private final Integer delay;

    /**
     * Constructor de la clase.
     *
     * @param applicationId
     *            Identificador único del proceso.
     */
    ManagedAsyncProcess(String applicationId) {
        this(applicationId, DEFAULT_DELAY);
    }

    /**
     * Constructor de la clase.
     *
     * @param applicationId
     *            Identificador único del proceso.
     * @param delay
     *            Pausa entre cada interación en milisegundos.
     */
    ManagedAsyncProcess(String applicationId, Integer delay) {
        this.applicationId = Objects.requireNonNull(applicationId, "applicationId no puede ser nulo");
        this.delay = Objects.requireNonNull(delay, "delay no puede ser nulo");

        status.computeIfAbsent(applicationId, k -> new AtomicReference<>(ManagedAsyncProcessStatusEnum.STOPPED));
        stopRequest.computeIfAbsent(applicationId, k -> new AtomicBoolean(false));
        percentageProcessed.computeIfAbsent(applicationId, k -> new AtomicDouble(0));
        failedItems.computeIfAbsent(applicationId, k -> Collections.synchronizedList(new ArrayList<>()));
        processedItems.computeIfAbsent(applicationId, k -> Collections.synchronizedList(new ArrayList<>()));
    }

    /**
     * Inicia el proceso en segundo plano, iterando sobre la lista de elementos proporcionada.
     *
     * @param data
     *            Parámetros para obtener los datos a procesar.
     */
    public void start(ManagedAsyncProcessDTO<C, V> data) throws ApiException, BusinessException, RuleException {
        if (!canStart()) {
            throw new ApiException("El proceso ya está en ejecución");
        }

        try {
            resetProcessState();

            long totalProcessedItems = 0;

            List<I> items = getItems(data.getCriteria());

            for (I item : items) {
                if (isStopRequested()) {
                    break;
                }

                try {
                    logger.debug("ApplicationId[{}] procesando registro: {}", applicationId, item);
                    processItem(item, data.getValues());
                } catch (Exception eItem) {
                    addFailedItem(getFailedItem(item, eItem));
                }

                totalProcessedItems++;

                setPercentageProcessed(((double) (totalProcessedItems * 100)) / items.size());

                UtilsEnum.instance.sleep(delay);
            }

            if (getFailedItems().isEmpty()) {
                markAsTerminate();
            } else {
                markAsErr();
            }
        } catch (RuleException | ApiException e) {
            markAsGeneralErr();
            throw new RuleException(e.getMessage());
        } catch (Exception e) {
            markAsGeneralErr();
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * Obtiene los elementos a procesor a partir de los datos proporcionado en <code>data</code>.
     * 
     * @param data
     *            Parámetros para obtener los datos a procesar.
     * @return Lista con los datos a procesar.
     */
    protected abstract List<I> getItems(C criteria) throws BusinessException, ApiException, RuleException;

    /**
     * Método abstracto que debe ser implementado para definir cómo se procesa cada elemento.
     *
     * @param item
     *            Elemento a procesar.
     * @throws RuleException
     */
    protected abstract void processItem(I item, V values) throws BusinessException, ApiException, RuleException;

    /**
     * Obtiene la información el error producido al procesar un elemento.
     * 
     * @param item
     *            Elemento que ha generado el error.
     * @param e
     *            Error producido.
     * @return Objeto con la información del error.
     */
    protected abstract F getFailedItem(I item, Exception e);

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
     * Marca el proceso como finalizado con error.
     */
    private void markAsErr() {
        status.get(applicationId).set(ManagedAsyncProcessStatusEnum.ERR);
    }

    /**
     * Marca el proceso como finalizado con error.
     */
    private void markAsGeneralErr() {
        status.get(applicationId).set(ManagedAsyncProcessStatusEnum.ERR_GENERAL);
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
    private void addFailedItem(F item) {
        failedItems.get(applicationId).add(item);
    }

    /**
     * Obtiene la lista de ítems que no pudieron procesarse.
     *
     * @return Lista de ítems no procesados.
     */
    @SuppressWarnings("unchecked")
    public List<F> getFailedItems() {
        return Collections.unmodifiableList((List<F>) failedItems.get(applicationId));
    }

    /**
     * Limpia la lista de ítems no procesados.
     */
    private void clearFailedItems() {
        failedItems.get(applicationId).clear();
    }

    /**
     * Agrega un ítem a la lista de ítems procesados.
     *
     * @param item
     *            Ítem procesado.
     */
    protected void addProcessedItem(P item) {
        processedItems.get(applicationId).add(item);
    }

    /**
     * Obtiene la lista de ítems que no pudieron procesarse.
     *
     * @return Lista de ítems no procesados.
     */
    @SuppressWarnings("unchecked")
    public List<P> getProcessedItems() {
        return Collections.unmodifiableList((List<P>) processedItems.get(applicationId));
    }

    /**
     * Limpia la lista de ítems no procesados.
     */
    private void clearProcessedItems() {
        processedItems.get(applicationId).clear();
    }

    /**
     * Resetea el estado del proceso antes de comenzar.
     */
    protected void resetProcessState() {
        setStopRequest(false);
        setPercentageProcessed(0);
        clearFailedItems();
        clearProcessedItems();
    }

    /**
     * Restablece el estado del proceso e inicializa los atributos del mismo.
     */
    public void resetStatus() throws ApiException {
        AtomicReference<ManagedAsyncProcessStatusEnum> statusRef = status.get(applicationId);

        while (true) {
            ManagedAsyncProcessStatusEnum currentStatus = statusRef.get();

            if (currentStatus == ManagedAsyncProcessStatusEnum.RUNNING)
                throw new ApiException("El proceso está en ejecución");

            if (currentStatus == ManagedAsyncProcessStatusEnum.STOPPED)
                return; // Ya está detenido

            if (statusRef.compareAndSet(currentStatus, ManagedAsyncProcessStatusEnum.STOPPED)) {
                resetProcessState();
                return;
            }
            // Si la comparación falla, otro hilo ha cambiado el estado, se reintenta
        }
    }
}
