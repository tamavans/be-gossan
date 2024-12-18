package es.gossan.be.app.it.verifactu;

import es.aeat.suministroinformacion.SiNoType;
import es.aeat.suministroinformacion.SistemaInformaticoType;

public class SistemaInformatico {

    private SistemaInformatico() {
        // Constructor privado para evitar instanciación
    }

    public static SistemaInformaticoType generar(String version) {
        SistemaInformaticoType sistemaInformaticoType = new SistemaInformaticoType();

        sistemaInformaticoType.setNombreRazon("Gossan Software Sal");
        sistemaInformaticoType.setNIF("B83699363");
        sistemaInformaticoType.setNombreSistemaInformatico("Gossan");
        sistemaInformaticoType.setIdSistemaInformatico("01");
        sistemaInformaticoType.setVersion("3.1");
        sistemaInformaticoType.setNumeroInstalacion("001");
        sistemaInformaticoType.setTipoUsoPosibleSoloVerifactu(SiNoType.N);
        sistemaInformaticoType.setTipoUsoPosibleMultiOT(SiNoType.S);
        sistemaInformaticoType.setIndicadorMultiplesOT(SiNoType.S); // TODO Indicador de que el sistema informático, en el momento de la generación de
                                                                    // este registro, está soportando la facturación de más de un obligado tributario.

        return sistemaInformaticoType;
    }

}
