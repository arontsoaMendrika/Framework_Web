package main.java.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import main.java.util.ApplicationContext;

@WebListener 
public class JpaListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
            ServletContext context = sce.getServletContext();
            ApplicationContext ctx = (ApplicationContext) context.getAttribute("applicationContext");
            if (ctx == null) {
                ctx = new ApplicationContext();
                context.setAttribute("applicationContext", ctx);
            }
            try {
                ctx.initPersistence();
                System.out.println("[JPA] EntityManagerFactory créée : " + ctx.getDbUrl());
            } catch (Throwable e) { 
                System.err.println("[JPA] Non initialisé : " + e);
            }
    }
   
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        try {
            ApplicationContext ctx = (ApplicationContext) sce.getServletContext().getAttribute("applicationContext");
            if (ctx != null) {
                ctx.close();
            }
        } catch (Throwable e) {
            System.err.println("[JPA] Erreur à la fermeture : " + e);
        }
    }
    
}
