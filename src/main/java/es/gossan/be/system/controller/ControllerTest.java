package es.gossan.be.system.controller;

import org.apache.commons.lang3.NotImplementedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.test.DataDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.error.management.IClassIdEnum;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_TEST)
public class ControllerTest {

    private enum TestClassIdEnum implements IClassIdEnum {

        CLASS_0000("0000", ControllerTest.class.getName()),

        ;

        private final String code;
        private final String name;

        private TestClassIdEnum(String code, String name) {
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

    private enum TestClassErrorEnum implements IClassErrorEnum {

        /**
         * Este es un mensaje de prueba que muestra el valor del par\u00E1metro: {0}
         */
        ERROR_9999("9999", "es.gossan.core.test.param"), //

        /**
         * Mensaje directo
         */
        ERROR_9998("9998", "Mensaje directo"), //

        /**
         * Este es un mensaje de prueba
         */
        ERROR_9997("9997", "es.gossan.core.test"), //

        /**
         * Mensaje directo con parámetro {0}
         */
        ERROR_9996("9996", "Mensaje directo que muestra el valor del parámetro: {0}"), //

        ;

        private final String code;
        private final String message;

        private TestClassErrorEnum(String code, String message) {
            this.code = code;
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return code + ": " + message;
        }

    }

    private static Logger logger = LoggerFactory.getLogger(ControllerTest.class);

    private final IUtilsMessages utilsMessages;

    @Autowired
    public ControllerTest(IUtilsMessages utilsMessages) {
        super();
        this.utilsMessages = utilsMessages;
    }

    @PostMapping(path = "/data")
    public DataDTO dataPost(@RequestBody DataDTO data) {
        return data;
    }

    @GetMapping(path = "/data")
    public DataDTO dataGet() {
        return new DataDTO();
    }

    @GetMapping(path = "/rule-exception-legacy-1")
    public void ruleExceptionLegacy1() {
        try {
            throw new RuleException("Mensaje directo");
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/rule-exception-legacy-2")
    public void ruleExceptionLegacy2() {
        try {
            throw new RuleException(utilsMessages.getMessage("es.gossan.core.test.param", "Esta es una excepción para los usuarios (LEGACY)"));
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/rule-exception-1")
    public void ruleException1() {
        try {
            throw new RuleException(TestClassIdEnum.CLASS_0000, TestClassErrorEnum.ERROR_9997);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/rule-exception-2")
    public void ruleException2() {
        try {
            throw new RuleException(TestClassIdEnum.CLASS_0000, TestClassErrorEnum.ERROR_9999, "Esta es una excepción para los usuarios");
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/rule-exception-3")
    public void ruleException3() {
        try {
            throw new RuleException(TestClassIdEnum.CLASS_0000, TestClassErrorEnum.ERROR_9998);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/rule-exception-4")
    public void ruleException4() {
        try {
            throw new RuleException(TestClassIdEnum.CLASS_0000, TestClassErrorEnum.ERROR_9996, "Esta es una excepción para los usuarios");
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/api-exception-1")
    public void apiException1() {
        try {
            throw new ApiException(TestClassIdEnum.CLASS_0000, TestClassErrorEnum.ERROR_9997);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/api-exception-2")
    public void apiException2() {
        try {
            throw new ApiException(TestClassIdEnum.CLASS_0000, TestClassErrorEnum.ERROR_9999, "Esta es una excepción para los desarrolladores");
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/api-exception-3")
    public void apiException3() {
        try {
            throw new ApiException(TestClassIdEnum.CLASS_0000, TestClassErrorEnum.ERROR_9998);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/api-exception-4")
    public void apiException4() {
        try {
            throw new ApiException(TestClassIdEnum.CLASS_0000, TestClassErrorEnum.ERROR_9996, "Esta es una excepción para los desarrolladores");
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/business-exception")
    public void businessException1() {
        try {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Esta es una excepción interna.");
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/business-mail-exception-legacy")
    public void businesMailExceptionLegacy() {
        try {
            throw new BusinessMailException("Excepción generada por el proceso de envío de correo (LEGACY).");
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/business-mail-exception")
    public void businessMailException() {
        try {
            throw new BusinessMailException(TestClassIdEnum.CLASS_0000, TestClassErrorEnum.ERROR_9999,
                    "Excepción generada por el proceso de envío de correo");
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/api-mail-exception-legacy")
    public void apiMailExceptionLegacy() {
        try {
            throw new ApiMailException("Excepción generada por el proceso de envío de correo (LEGACY).");
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/api-mail-exception")
    public void apiMailException() {
        try {
            throw new ApiMailException(TestClassIdEnum.CLASS_0000, TestClassErrorEnum.ERROR_9999,
                    "Excepción generada por el proceso de envío de correo");
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/other-exception")
    public void otherException() {
        try {
            throw new NotImplementedException("Cualquier otro tipo de excepción.");
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
