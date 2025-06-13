package com.example.spring_boot_learning.serviceImpl.criteria_builder_methods;

import com.example.spring_boot_learning.entity.UserDetails;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class UserDetailsCriteriaBuildersMethods {
    public boolean findEmailId(EntityManager entityManager, String emailId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<UserDetails> cq = cb.createQuery(UserDetails.class);
        Root<UserDetails> root = cq.from(UserDetails.class);
        cq.select(root).where(cb.equal(root.get("emailId"), emailId));
        List<UserDetails> results = entityManager.createQuery(cq).getResultList();
        return results.isEmpty();
    }

    public UserDetails checkPassword(EntityManager entityManager, String emailId){
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<UserDetails> cQ  = cb.createQuery(UserDetails.class);
        Root<UserDetails> root = cQ.from(UserDetails.class);
        cQ.select(root).where(cb.equal(root.get("emailId"),emailId));
        return entityManager.createQuery(cQ).getSingleResult();
    }

}
