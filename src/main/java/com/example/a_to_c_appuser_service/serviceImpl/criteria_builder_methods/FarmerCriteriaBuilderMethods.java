package com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods;

import com.example.a_to_c_appuser_service.entity.Farmer;
import com.example.a_to_c_appuser_service.entity.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FarmerCriteriaBuilderMethods {

    public boolean isProductAvailable(EntityManager entityManager, String name) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);
        Root<Product> root = cq.from(Product.class);
        cq.select(root).where(cb.equal(root.get("name"), name));
        List<Product> results = entityManager.createQuery(cq).getResultList();
        return results.isEmpty();
    }


    public boolean isFarmerEmailAvailable(EntityManager entityManager, String emailId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Farmer> cq = cb.createQuery(Farmer.class);
        Root<Farmer> root = cq.from(Farmer.class);
        cq.select(root).where(cb.equal(root.get("emailId"), emailId));
        List<Farmer> results = entityManager.createQuery(cq).getResultList();
        return results.isEmpty();
    }

    public Farmer fetchFarmer(EntityManager entityManager, String emailId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Farmer> cq = cb.createQuery(Farmer.class);
        Root<Farmer> root = cq.from(Farmer.class);
        cq.select(root).where(cb.equal(root.get("emailId"), emailId));
        return entityManager.createQuery(cq).getSingleResult();
    }
    public Farmer getFarmerByEmail(EntityManager em, String emailId) {
        String jpql = "SELECT f FROM Farmer f WHERE f.emailId = :emailId";
        return em.createQuery(jpql, Farmer.class)
                .setParameter("emailId", emailId)
                .getSingleResult(); // will throw if not found
    }

}
