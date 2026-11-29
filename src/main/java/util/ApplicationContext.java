package main.java.util;

import jakarta.servlet.http.HttpSession;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ApplicationContext {
    private final Map<String, MySession> sessions = new ConcurrentHashMap<>();

    public MySession getOrCreate(HttpSession httpSession) {
        MySession mySession = sessions.computeIfAbsent(httpSession.getId(), id -> new MySession(httpSession));
        mySession.bind(httpSession);  
        return mySession;
    }

    public void remove(String sessionId) {
        sessions.remove(sessionId);
    }

    private String dbUrl = "jdbc:mysql://localhost:3306/hopital?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC";
    private String dbUser = "root";
    private String dbPassword = "";
    private String dbDriver = "com.mysql.cj.jdbc.Driver";
    private String persistenceUnit = "hopitalPU";

    private EntityManagerFactory emf;

        public void initPersistence() {
        Map<String, Object> config = new HashMap<>();
        config.put("jakarta.persistence.jdbc.url", dbUrl);
        config.put("jakarta.persistence.jdbc.user", dbUser);
        config.put("jakarta.persistence.jdbc.password", dbPassword);
        config.put("jakarta.persistence.jdbc.driver", dbDriver);
        this.emf = Persistence.createEntityManagerFactory(persistenceUnit, config);
    }

    public EntityManager createEntityManager() {
        if (emf == null) {
            throw new IllegalStateException("JPA non initialisé (jars Hibernate dans WEB-INF/lib ? persistence.xml ?)");
        }
        return emf.createEntityManager();
    }

    public String getDbUrl() {
        return dbUrl;
    }

    public void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
    
    private final Map<String, Object> controllers = new ConcurrentHashMap<>();

    public Object getOrCreateController(Class<?> clazz) throws ReflectiveOperationException {
        String key = clazz.getName();
        Object instance = controllers.get(key);
        if (instance == null) {
            synchronized (controllers) { 
                instance = controllers.get(key);
                if (instance == null) {
                    instance = clazz.getDeclaredConstructor().newInstance();
                    controllers.put(key, instance);
                }
            }
        }
        return instance;
    }

}