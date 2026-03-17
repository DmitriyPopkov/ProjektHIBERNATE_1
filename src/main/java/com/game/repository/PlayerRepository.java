package com.game.repository;

import com.game.entity.Player;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;
import org.hibernate.query.NativeQuery;

import org.springframework.stereotype.Repository;

import java.util.*;

@Repository(value = "db")
public class PlayerRepository {
    private final SessionFactory sessionFactory;
    public PlayerRepository() {
        Properties properties = new Properties();

         properties.put(Environment.DRIVER, "com.p6spy.engine.spy.P6SpyDriver");
      // properties.put(Environment.DRIVER, "org.postgresql.Driver");
         properties.put(Environment.URL, "jdbc:p6spy:postgresql://localhost:5432/game");
         //properties.put(Environment.URL, "jdbc:postgresql://localhost:5432/game");
        properties.put(Environment.DIALECT, "org.hibernate.dialect.PostgreSQLDialect");


        properties.put(Environment.USER, "postgres");
        properties.put(Environment.PASS, "postgres");



        properties.put(Environment.SHOW_SQL, "true");

        properties.put(Environment.HBM2DDL_AUTO, "update");



        Configuration configuration = new Configuration();
        configuration.setProperties(properties);
        configuration.addAnnotatedClass(Player.class);

        sessionFactory = configuration.buildSessionFactory();


    }

    public List<Player> getAll(int pageNumber, int pageSize) {
        try (Session session = sessionFactory.openSession()) {
            String sql = "SELECT * FROM rpg.player LIMIT :limit OFFSET :offset";
            NativeQuery<Player> query = session.createNativeQuery(sql, Player.class);
            query.setParameter("limit", pageSize);
            query.setParameter("offset", pageNumber * pageSize);
            return query.getResultList();
        }

    }

    public int getAllCount() {
        try (Session session = sessionFactory.openSession()) {
            Long count = session
                    .createNamedQuery("Player.getCount", Long.class)
                    .getSingleResult();
            return count.intValue();
        }

    }

    public Player save(Player player) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            session.save(player);
            transaction.commit();
            return player;
        }
    }

    public Player update(Player player) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.update(player);
            transaction.commit();
            return player;
        }
    }

    public Optional<Player> findById(long id) {
        try (Session session = sessionFactory.openSession()) {
            Player player = session.get(Player.class, id);
            return Optional.ofNullable(player);
        }
    }

    public void delete(Player player) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.delete(player);
            transaction.commit();
        }
    }
    public void beforeStop() {
        sessionFactory.close();
    }


}