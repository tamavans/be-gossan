package es.gossan.be.clients.parlem.dto;

public enum ParlemBbsNotificaionPRStatusEnum {
    NO_READ(0),

    READ(1),

    ERROR(2);

    private int status;

    private ParlemBbsNotificaionPRStatusEnum(int value) {
        this.status = value;
    }

    public int value() {
        return this.status;
    }

    public static ParlemBbsNotificaionPRStatusEnum get(int value) {
        for (ParlemBbsNotificaionPRStatusEnum item : ParlemBbsNotificaionPRStatusEnum.values()) {
            if (item.value() == value)
                return item;
        }
        return null;
    }
}
