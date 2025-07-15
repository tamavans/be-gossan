package es.gossan.be.process.business;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.core.BasicDTO;
import es.gossan.common.process.dto.FailedItemDTO;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.lucene.business.ILuceneIncidenceBusiness;

@Component
@RequestScope
public class ProcessLuceneIncidenceIndexar extends ManagedAsyncProcess<BasicDTO, BasicDTO, Date, Date, FailedItemDTO<Date>> {

    private final IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private final ILuceneIncidenceBusiness luceneIncidenceBusiness;

    @Autowired
    ProcessLuceneIncidenceIndexar( //
            IContextApp contextApp, //
            IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness, //
            ILuceneIncidenceBusiness luceneIncidenceBusiness //
    ) {
        super(ProcessLuceneIncidenceIndexar.class.getName() + "." + contextApp.getProfile().name());
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
        this.luceneIncidenceBusiness = luceneIncidenceBusiness;
    }

    @Override
    protected List<Date> getItems(BasicDTO data) throws BusinessException, ApiException, RuleException {
        if (!luceneIncidenceBusiness.isActiveLucene())
            throw new RuleException(FinalKeyPropertiesEnum.LUCENE_MSG_FUNCTIONALITY_NOT_ACTIVE);

        List<Date> fechas = new ArrayList<>();

        // Generamos una lista con todas las fechas a procesar
        Date maxFecIntroduccion = incidenciasPasosSPBusiness.maxFecIntroduccion();
        Date minFecIntroduccion = incidenciasPasosSPBusiness.minFecIntroduccion();

        if (maxFecIntroduccion != null && minFecIntroduccion != null) {
            Calendar fechaProcesar = Calendar.getInstance();
            fechaProcesar.setTime(maxFecIntroduccion);

            while (fechaProcesar.getTime().compareTo(minFecIntroduccion) >= 0) {
                fechas.add(fechaProcesar.getTime());

                fechaProcesar.add(Calendar.DAY_OF_MONTH, -1);
            }
        }

        // Limpiamos el directorio para generar el nuevo índice
        luceneIncidenceBusiness.cleanPath();

        return fechas;
    }

    @Override
    protected void processItem(Date item, BasicDTO values) throws BusinessException, ApiException {
        try {
            IncidenciasPasosSPDTO incidenciasPasosFind = new IncidenciasPasosSPDTO();

            incidenciasPasosFind.setFecIntroduccion(item);
            incidenciasPasosFind.setFecHasta(item);

            List<IncidenciasPasosSPDTO> listIncidenciasPasosIndexar = incidenciasPasosSPBusiness.find(incidenciasPasosFind);

            if (listIncidenciasPasosIndexar != null && !listIncidenciasPasosIndexar.isEmpty()) {

                // Carga la información extra de las incidencias superiores al índice 101, las 101 primeras ya viene la
                // información al hacer el find
                if (listIncidenciasPasosIndexar.size() > 101) {
                    incidenciasPasosSPBusiness.loadExtraData(listIncidenciasPasosIndexar, 102, listIncidenciasPasosIndexar.size() - 1);
                }

                luceneIncidenceBusiness.createDocument(listIncidenciasPasosIndexar);
            }
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected FailedItemDTO<Date> getFailedItem(Date item, Exception e) {
        FailedItemDTO<Date> failedItem = new FailedItemDTO<>();
        failedItem.setObject(item);
        failedItem.setException(e.getMessage());
        return failedItem;
    }

}
