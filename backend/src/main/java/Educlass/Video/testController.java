package Educlass.Video;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/signal")
public class testController {
    @GetMapping("/getData")
    public String print(){
        return "hello";
    }
}
