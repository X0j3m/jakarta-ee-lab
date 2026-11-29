package com.x0j3m.data;

import com.x0j3m.model.entity.PoliticianEntity;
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

    @Transactional
    public List<PoliticianEntity> getAllByPartyId(UUID partyId) {
        return entityManager.createQuery(
                        "SELECT p FROM PoliticianEntity p WHERE p.politicalParty.id = :partyId",
                        PoliticianEntity.class
                )
                .setParameter("partyId", partyId)
                .getResultList();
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
