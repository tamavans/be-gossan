package es.gossan.be.system.controller;

import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.common.dto.test.DataDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_TEST)
public class ControllerTest {
    @PostMapping(path = "/data")
    public DataDTO dataPost(@RequestBody DataDTO data) {
        return data;
    }

    @GetMapping(path = "/data")
    public DataDTO dataGet() {
        return new DataDTO();
    }
}
