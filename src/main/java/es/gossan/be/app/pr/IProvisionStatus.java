package es.gossan.be.app.pr;

import es.gossan.common.dto.app.pr.ProvisionEnum;

public interface IProvisionStatus {
    boolean isActive(ProvisionEnum provision);
}
