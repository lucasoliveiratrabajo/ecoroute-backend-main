package ECORoutePES22.ECORoute.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    //http://localhost:8080/api/hello para local testing
    @GetMapping("/api/hello")
    public String hello() {

        return "inici sessio";
    }
}
