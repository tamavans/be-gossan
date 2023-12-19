package es.gossan.be.error.management;

public enum ClassIdEnum {

    /**
     * Class: genericErrors AdapterBasicBusiness
     */
    CLASS_0000("0000", "genericErrors"), //
    /**
     * Class: es.gossan.be.app.cc.abonados.business.AbonadosDescTarifCCBusiness
     */
    CLASS_0001("0001", "es.gossan.be.app.cc.abonados.business.AbonadosDescTarifCCBusiness"), //
    /**
     * Class: es.gossan.be.app.cc.almacen.business.IVOrdenesCCBusiness
     */
    CLASS_0002("0002", "es.gossan.be.app.cc.almacen.business.IVOrdenesCCBusiness"), //
    /**
     * Class: es.gossan.be.app.cc.almacen.business.IVStocksAtributosCCBusiness
     */
    CLASS_0003("0003", "es.gossan.be.app.cc.almacen.business.IVStocksAtributosCCBusiness"), //
    /**
     * Class: es.gossan.be.app.cc.almacen.business.IVOrdenListaCCBusiness
     */
    CLASS_0004("0004", "es.gossan.be.app.cc.almacen.business.IVOrdenListaCCBusiness"), //
    /**
     * Class: es.gossan.gosbilling.clientes.cc.business.ClienteCCBusiness
     */
    CLASS_0005("0005", "es.gossan.gosbilling.clientes.cc.business.ClienteCCBusiness"), //
    /**
     * Class: es.gossan.be.app.cc.almacen.business.IVAlmacenCCBusiness
     */
    CLASS_0006("0006", "es.gossan.gosbilling.clientes.cc.business.IVAlmacenCCBusiness"), //
    /**
     * Class: es.gossan.be.app.cc.almacen.business.IVArticulosCCBusiness
     */
    CLASS_0007("0007", "es.gossan.be.app.cc.almacen.business.IVArticulosCCBusiness"), //
    /**
     * Class: es.gossan.be.app.cc.almacen.business.IVCATArticulosCCBusiness
     */
    CLASS_0008("0008", "es.gossan.be.app.cc.almacen.business.IVCATArticulosCCBusiness"), //
    /**
     * Class: es.gossan.be.app.cc.almacen.business.IVProveedorCCBusiness
     */
    CLASS_0009("0009", "es.gossan.be.app.cc.almacen.business.IVProveedorCCBusiness"), //
    /**
     * Class: es.gossan.be.app.cc.almacen.business.IVCTOCCBusiness
     */
    CLASS_0010("0010", "es.gossan.be.app.cc.almacen.business.IVCTOCCBusiness"), //
    /**
     * Class: es.gossan.be.app.cc.abonados.business.AbonadosCCBusiness
     */
    CLASS_0011("0011", "es.gossan.be.app.cc.abonados.business.AbonadosCCBusiness"), //
    /**
     * Class: es.gossan.be.app.co.cobros.business.CollectionCOBusiness
     */
    CLASS_0012("0012", "es.gossan.be.app.co.cobros.business.CollectionCOBusiness"), //
    /**
     * Class: es.gossan.be.app.co.cobros.business.CollectionCOBusiness
     */
    CLASS_0013("0013", "es.gossan.be.security.business.GossanUserDetailsBusiness"), //

    ;

    private final String code;
    private final String name;

    private ClassIdEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    @Override
    public String toString() {
        return code + ": " + name;
    }
}
