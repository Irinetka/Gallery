package com.example.gallery;

import com.example.gallery.console.ConsoleApp;
import com.example.gallery.exception.GalleryException;
import com.example.gallery.service.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class GalleryApplication {

    private static final Logger log = LoggerFactory.getLogger(GalleryApplication.class);

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(GalleryApplication.class, args);
        log.info("Spring context started successfully");

        ConsoleApp app = new ConsoleApp(
                context.getBean(UserService.class), context.getBean(AuthService.class),
                context.getBean(AuthorService.class), context.getBean(CategoryService.class),
                context.getBean(ExhibitService.class), context.getBean(ExhibitionService.class),
                context.getBean(ReviewService.class), context.getBean(TicketService.class),
                context.getBean(MultiThreadService.class)
        );

        try {
            app.start();
        } catch (GalleryException e) {
            log.error("FATAL: {} | Hint: {}", e.getMessage(), e.getHint());
            System.out.println("FATAL: " + e.getMessage());
            System.out.println("How to fix: " + e.getHint());
        } catch (Exception e) {
            log.error("Unexpected error", e);
            System.out.println("Unexpected error: " + e.getMessage());
            System.out.println("How to fix: check the database connection and logs.");
        } finally {
            log.info("Application is shutting down...");
            System.out.println("Application is shutting down...");
            ((ConfigurableApplicationContext) context).close();
        }
    }
}