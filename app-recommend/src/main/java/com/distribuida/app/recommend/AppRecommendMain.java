package com.distribuida.app.recommend;

import com.distribuida.app.recommend.servicios.BooksAiService;
import io.micronaut.context.event.ApplicationEventListener;
import io.micronaut.runtime.Micronaut;
import io.micronaut.runtime.event.annotation.EventListener;
import io.micronaut.runtime.server.event.ServerStartupEvent;
import jakarta.inject.Singleton;

@Singleton
public class AppRecommendMain implements ApplicationEventListener<ServerStartupEvent> {

    private final BooksAiService booksAiService;

    public AppRecommendMain(BooksAiService booksAiService) {
        this.booksAiService = booksAiService;
    }

    public static void main(String[] args) {
        Micronaut.run(AppRecommendMain.class, args);
    }

    @Override
    @EventListener
    public void onApplicationEvent(ServerStartupEvent event) {
        var res = booksAiService.recomendar("Spring in Action");
        System.out.println(res);
    }
}
