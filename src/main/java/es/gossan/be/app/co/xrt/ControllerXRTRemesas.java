package es.gossan.be.app.co.xrt;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cobros.business.IRemesaCOBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.co.cobros.RemesaCODTO;
import es.gossan.common.dto.app.co.cobros.RemesaInfoDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/xrt/remesas")
public class ControllerXRTRemesas {

    private static Logger logger = Logger.getLogger(ControllerXRTRemesas.class);

    @Autowired
    private IRemesaCOBusiness remesaBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;

    @GetMapping(path = "/info")
    public RemesaInfoDTO obtenerInfo() {

        RemesaInfoDTO remesaInfo = new RemesaInfoDTO();

        try {

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_GENDEBITO);

            if (param != null && !param.getValor().isEmpty())
                remesaInfo.setPathRemesasGeneradas(param.getValor());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_PERFIL);

            if (param != null && !param.getValor().isEmpty())
                remesaInfo.setNombreOperador(param.getValor());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.REM_MACHINE);

            if (param != null && !param.getValor().isEmpty())
                remesaInfo.setIpSSH(param.getValor());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.REM_PASSWD);

            if (param != null && !param.getValor().isEmpty())
                remesaInfo.setPasswordSSH(param.getValor());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.REM_PORT);

            if (param != null && !param.getValor().isEmpty())
                remesaInfo.setPuertoSSH(param.getValor());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.REM_USUARIO);

            if (param != null && !param.getValor().isEmpty())
                remesaInfo.setUsuarioSSH(param.getValor());

            RemesaCODTO remesa = new RemesaCODTO();
            remesa.setTratado(5);

            List<RemesaCODTO> listado = remesaBusiness.find(remesa);

            if (listado != null && !listado.isEmpty()) {
                List<String> ficheros = new ArrayList<String>();
                for (RemesaCODTO remesaCODTO : listado) {
                    ficheros.add(remesaCODTO.getFicheroRemesa());
                }

                remesaInfo.setFicherosPendientes(ficheros);
            }

        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }

        return remesaInfo;
    }

    @RequestMapping(path = "/updateRemesaTratata/{id}", method = RequestMethod.PUT)
    public void marcaRemesaTratata(@PathVariable String id) {

        RemesaCODTO remesa = new RemesaCODTO();
        remesa.setId(Long.parseLong(id));

        try {

            remesa = remesaBusiness.findById(remesa);

            if (remesa != null) {
                remesa.setTratado(1);
                remesaBusiness.updateRemesaTratada(remesa);
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception e) {
            throw new InternalErrorException();
        }

    }

}
