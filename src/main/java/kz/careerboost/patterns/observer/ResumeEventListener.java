package kz.careerboost.patterns.observer;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ResumeEventListener {

    @EventListener
    public void handleResumeChanged(ResumeChangedEvent event) {

        System.out.println(
                "OBSERVED: Resume ID = "
                + event.resumeId()
                + ", action = "
                + event.action()
        );
    }
}