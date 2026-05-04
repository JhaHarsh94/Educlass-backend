package Educlass.Controllers;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import Educlass.AuthUtil;
import Educlass.DataBaseQuery.meetingTable;
import Educlass.DataBaseQuery.meetingTableRepo;
import Educlass.Quiz.QuizQuestion;
import Educlass.Quiz.QuizRequest;
import Educlass.Quiz.QuizService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/home")
// @CrossOrigin(origins = {"http://localhost:5173","http://192.168.1.44:5173"})
// @CrossOrigin(origins = "*")
@CrossOrigin(origins = {"http://localhost:5173"}, allowedHeaders = "*")

public class HomeController {
    @Autowired
    private AuthUtil authUtil; // hold login functionality
    @Autowired
    private QuizService quizService;
    @Autowired
    private meetingTableRepo mtr;
    private static final Logger logger = LoggerFactory.getLogger(meetingTable.class);

    @GetMapping("/getData")
    public String getData(@RequestHeader("Authorization") String authorizationHeader) {
        // 1. Extract the raw JWT from the header string "Bearer <JWT>"
        String jwtToken = authorizationHeader.substring(7);
        System.out.println(jwtToken);

        // 2. Pass the token to your utility method
        System.out.println(authUtil.extractRoles(jwtToken));
        return "you access protected data";
    }

    @PostMapping("/generateQuiz")
    public List<QuizQuestion> generateQuiz(@RequestBody QuizRequest request) {

        System.out.println("no of questions " + request.getNumQuestions());
        System.out.println("topic  " + request.getTopic());

        return quizService.generateQuiz(request.getNumQuestions(), request.getTopic());
    }

    @GetMapping("/uniqueCode")
    public Map<String, String> getUniqueCode() {

        long num = ThreadLocalRandom.current().nextInt(100000, 10000000);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        String username = auth.getName();
        meetingTable meetingTableObject = new meetingTable(num, username);
        logger.info(username);
        meetingTable mt = mtr.findByRoomId(num);
        if (mt == null) {
            mtr.insertIntoMeetingTable(num, username);
        } else {
            logger.info("room id already Exist");
            int attempt = 0;
            while (attempt < 5) {
                long check = ThreadLocalRandom.current().nextInt(100000, 10000000);
                meetingTable mt2 = mtr.findByRoomId(check);
                if (mt2 == null) {
                    mtr.insertIntoMeetingTable(check, username);
                    num = check;
                    break;
                }
                attempt += 1;
            }
        }
        return Map.of("meetingCode", num + "");
    }

    @GetMapping("/allPreviousMeetings/{email}")
    public List<meetingTable> getAllPreviousMeeting(
            @PathVariable String email) {
        return mtr.allPreviousMeetings(email);
    }

}
