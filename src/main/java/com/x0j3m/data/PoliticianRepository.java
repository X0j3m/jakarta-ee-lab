package com.x0j3m.data;

import com.x0j3m.model.entity.PoliticianEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
@NoArgsConstructor
public class PoliticianRepository {

    @PersistenceContext(unitName = "H2PersistenceUnit")
    private EntityManager entityManager;

//    @Transactional
//    public List<PoliticianEntity> getAll() {
//        return entityManager.createQuery("SELECT p FROM PoliticianEntity p ORDER BY p.id", PoliticianEntity.class).getResultList();
//    }

    @Transactional
    public List<PoliticianEntity> getAll() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<PoliticianEntity> cq = cb.createQuery(PoliticianEntity.class);
        Root<PoliticianEntity> root = cq.from(PoliticianEntity.class);

        cq.select(root).orderBy(cb.asc(root.get("id")));

        return entityManager.createQuery(cq).getResultList();
    }

    public List<PoliticianEntity> findFilteredByParty(
            UUID partyId,
            String name,
            String surname,
            LocalDate birthDate,
            Integer constituency,
            UUID userId,
            Integer version,
            LocalDateTime creationDate,
            LocalDateTime modificationDate) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<PoliticianEntity> cq = cb.createQuery(PoliticianEntity.class);
        Root<PoliticianEntity> root = cq.from(PoliticianEntity.class);

        List<Predicate> predicates = new ArrayList<>();

        predicates.add(cb.equal(root.get("politicalParty").get("id"), partyId));

        if (name != null && !name.isBlank()) {
            predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.trim().toLowerCase() + "%"));
        }

        if (surname != null && !surname.isBlank()) {
            predicates.add(cb.like(cb.lower(root.get("surname")), "%" + surname.trim().toLowerCase() + "%"));
        }

        if (birthDate != null) {
            predicates.add(cb.equal(root.get("birthDate"), birthDate));
        }

        if (constituency != null) {
            predicates.add(cb.equal(root.get("constituency"), constituency));
        }

        if (userId != null) {
            predicates.add(cb.equal(root.get("user").get("id"), userId));
        }

        if (version != null) {
            predicates.add(cb.equal(root.get("version"), version));
        }

        if (creationDate != null) {
            predicates.add(cb.equal(root.get("creationDate"), creationDate));
        }

        if (modificationDate != null) {
            predicates.add(cb.equal(root.get("modificationDate"), modificationDate));
        }

        cq.where(cb.and(predicates.toArray(new Predicate[0])));

        return entityManager.createQuery(cq).getResultList();
    }

//    @Transactional
//    public List<PoliticianEntity> getAllByPartyId(UUID partyId) {
//        return entityManager.createQuery(
//                        "SELECT p FROM PoliticianEntity p WHERE p.politicalParty.id = :partyId",
//                        PoliticianEntity.class
//                )
//                .setParameter("partyId", partyId)
//                .getResultList();
//    }

    @Transactional
    public List<PoliticianEntity> getAllByPartyId(UUID partyId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<PoliticianEntity> cq = cb.createQuery(PoliticianEntity.class);
        Root<PoliticianEntity> root = cq.from(PoliticianEntity.class);

        cq.select(root).where(
                cb.equal(root.get("politicalParty").get("id"), partyId)
        );

        return entityManager.createQuery(cq).getResultList();
    }

//    @Transactional
//    public List<PoliticianEntity> getAllByPartyIdAndUsername(UUID partyId, String username) {
//        return entityManager.createQuery(
//                        "SELECT p FROM PoliticianEntity p WHERE p.politicalParty.id = :partyId AND p.user.username = :username",
//                        PoliticianEntity.class
//                )
//                .setParameter("partyId", partyId)
//                .setParameter("username", username)
//                .getResultList();
//    }

    @Transactional
    public List<PoliticianEntity> getAllByPartyIdAndUsername(UUID partyId, String username) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<PoliticianEntity> cq = cb.createQuery(PoliticianEntity.class);
        Root<PoliticianEntity> root = cq.from(PoliticianEntity.class);

        cq.select(root).where(
                cb.and(
                        cb.equal(root.get("politicalParty").get("id"), partyId),
                        cb.equal(root.get("user").get("username"), username)
                )
        );

        return entityManager.createQuery(cq).getResultList();
    }

    @Transactional
    public Optional<PoliticianEntity> getById(UUID id) {
        return Optional.ofNullable(entityManager.find(PoliticianEntity.class, id));
    }

    @Transactional
    public boolean belongsToPoliticalParty(UUID id, UUID politicalPartyId) {
        try {
            PoliticianEntity politician = entityManager.find(PoliticianEntity.class, id);
            return politician.getPoliticalParty().getId().equals(politicalPartyId);
        } catch (Exception e) {
            return false;
        }
    }

    @Transactional
    public void save(PoliticianEntity p) {
        if (entityManager.find(PoliticianEntity.class, p.getId()) == null) {
            entityManager.persist(p);
        } else {
            entityManager.merge(p);
        }
    }

    @Transactional
    public void delete(UUID id) {
        entityManager.remove(entityManager.find(PoliticianEntity.class, id));
    }
}
