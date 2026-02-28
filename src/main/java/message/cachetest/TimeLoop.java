package message.cachetest;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Timer;
import java.util.TimerTask;

@Component
public class TimeLoop {
    @Autowired StringGenerator stringGenerator;

//    @PostConstruct
//    void init() {
//        new Timer().scheduleAtFixedRate(new TimerTask() {
//            @Override
//            public void  run() {
//                String simple = stringGenerator.buildSimpleString();
//                String cached = stringGenerator.buildCachedString();
//
//                System.out.println("Mensagem automatica de package:cachetest/TimerLoop.java: "+simple + " cached: "+cached);
//            }
//        }, 2000L, 2000L);
//    }
}
