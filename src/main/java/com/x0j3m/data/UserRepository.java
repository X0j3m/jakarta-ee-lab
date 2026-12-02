package com.x0j3m.data;

import com.x0j3m.model.entity.PoliticalPartyEntity;
import com.x0j3m.model.entity.UserEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
@NoArgsConstructor(force = true)
public class UserRepository {

    @PersistenceContext(unitName = "H2PersistenceUnit")
    private EntityManager entityManager;

//    @Transactional
//    public List<UserEntity> getAll() {
//        return entityManager.createQuery("SELECT u FROM UserEntity u ORDER BY u.username", UserEntity.class).getResultList();
//    }

    @Transactional
    public List<UserEntity> getAll() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<UserEntity> cq = cb.createQuery(UserEntity.class);
        Root<UserEntity> root = cq.from(UserEntity.class);

        cq.select(root).orderBy(cb.asc(root.get("username")));

        return entityManager.createQuery(cq).getResultList();
    }

    @Transactional
    public Optional<UserEntity> getById(UUID id) {
        return Optional.ofNullable(entityManager.find(UserEntity.class, id));
    }

//    @Transactional
//    public Optional<UserEntity> getByUsername(String username) {
//        return entityManager.createQuery("SELECT u FROM UserEntity u WHERE u.username = :username", UserEntity.class)
//                .setParameter("username", username)
//                .getResultList().stream().findFirst();
//    }

    @Transactional
    public Optional<UserEntity> getByUsername(String username) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<UserEntity> cq = cb.createQuery(UserEntity.class);
        Root<UserEntity> root = cq.from(UserEntity.class);

        cq.select(root).where(
                cb.equal(root.get("username"), username)
        );

        return entityManager.createQuery(cq).getResultList().stream().findFirst();
    }

    @Transactional
    public void save(UserEntity user) {
        if (entityManager.find(UserEntity.class, user.getId()) == null) {
            entityManager.persist(user);
        } else {
            entityManager.merge(user);
        }
    }

    @Transactional
    public void delete(UUID id) {
        entityManager.remove(entityManager.find(UserEntity.class, id));
    }
}
