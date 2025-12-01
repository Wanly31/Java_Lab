package ua. listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j. Logger;
import org.slf4j.LoggerFactory;
import ua.service. RepositoryService;

@WebListener
public class AppContextListener implements ServletContextListener {
    private static final Logger logger = LoggerFactory.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("╔════════════════════════════════════════════════════════════════╗");
        logger.info("║       APPLICATION STARTING - INITIALIZING CONTEXT              ║");
        logger.info("╚════════════════════════════════════════════════════════════════╝");

        try {
            // Initialize repository service and load data from files
            RepositoryService repositoryService = RepositoryService. getInstance();
            repositoryService. loadAllDataFromFiles();

            // Store in servlet context for access by servlets
            sce.getServletContext().setAttribute("repositoryService", repositoryService);

            logger.info("✓ Application initialized successfully");
            logger.info("  - Users: {}", repositoryService.getAllUsers().size());
            logger. info("  - Posts: {}", repositoryService.getAllPosts(). size());
            logger.info("  - Comments: {}", repositoryService.getAllComments().size());

        } catch (Exception e) {
            logger.error("✗ Error initializing application: {}", e.getMessage(), e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("╔════════════════════════════════════════════════════════════════╗");
        logger.info("║       APPLICATION STOPPING - SAVING DATA                       ║");
        logger.info("╚════════════════════════════════════════════════════════════════╝");

        try {
            // Save all data to files before shutdown
            RepositoryService repositoryService =
                    (RepositoryService) sce.getServletContext().getAttribute("repositoryService");

            if (repositoryService != null) {
                repositoryService. saveAllDataToFiles();
                logger.info("✓ Data saved successfully");
            }

        } catch (Exception e) {
            logger.error("✗ Error saving data: {}", e.getMessage(), e);
        }

        logger.info("✓ Application stopped");
    }
}