package es.gossan.be.error.management;

public enum ClassIdEnum {

    CLASS_0000("0000", "genericErrors"), //
    CLASS_0001("0001", "es.gossan.be.app.cc.abonados.business.AbonadosDescTarifCCBusiness"), //
    CLASS_0002("0002", "es.gossan.be.app.cc.almacen.business.IVAlmacenCCBusiness"); //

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
