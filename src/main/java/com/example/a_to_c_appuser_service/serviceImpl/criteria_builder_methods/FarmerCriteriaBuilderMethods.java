package com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods;

import com.example.a_to_c_appuser_service.entity.Farmer;
import com.example.a_to_c_appuser_service.entity.FarmerApproval;
import com.example.a_to_c_appuser_service.entity.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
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

    public Farmer fetchFarmerById(EntityManager entityManager,Long id){
        try {
        return entityManager.createQuery(
                        "SELECT f FROM Farmer f WHERE f.id = :id", Farmer.class)
                .setParameter("id", id)
                .getSingleResult();
    } catch (NoResultException e) {
        return null;
    }
    }
    public FarmerApproval fetchApprovalByFarmerId(EntityManager entityManager, Long farmerId) {
        try {
            return entityManager.createQuery(
                            "SELECT f FROM FarmerApproval f WHERE f.farmer.id = :farmerId",
                            FarmerApproval.class
                    )
                    .setParameter("farmerId", farmerId)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public boolean isFarmerEmailAvailable(EntityManager entityManager, String emailId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Farmer> cq = cb.createQuery(Farmer.class);
        Root<Farmer> root = cq.from(Farmer.class);
        cq.select(root).where(cb.equal(root.get("emailId"), emailId));
        List<Farmer> results = entityManager.createQuery(cq).getResultList();
        return results.isEmpty();
    }

    public List<Farmer> fetchPendingFarmers(EntityManager entityManager,String status) {
        return entityManager.createQuery(
                        "SELECT f FROM Farmer f WHERE f.status = :status", Farmer.class)
                .setParameter("status", status)
                .getResultList();
    }

    public Farmer getFarmerByEmail(EntityManager em, String emailId) {
        String jpql = "SELECT f FROM Farmer f WHERE f.emailId = :emailId";
        return em.createQuery(jpql, Farmer.class)
                .setParameter("emailId", emailId)
                .getSingleResult();
    }

    public List<Product> getProductsByFarmerEmailOrId(EntityManager em, String farmerEmailId, Long farmerId) {
        StringBuilder jpql = new StringBuilder("SELECT p FROM Product p JOIN FETCH p.farmer f WHERE 1=1");
        if (farmerEmailId != null && !farmerEmailId.isBlank()) {
            jpql.append(" AND LOWER(f.emailId) = :emailId");
        }
        if (farmerId != null) {
            jpql.append(" AND f.id = :farmerId");
        }
        TypedQuery<Product> query = em.createQuery(jpql.toString(), Product.class);
        if (farmerEmailId != null && !farmerEmailId.isBlank()) {
            query.setParameter("emailId", farmerEmailId.trim().toLowerCase());
        }
        if (farmerId != null) {
            query.setParameter("farmerId", farmerId);
        }
        return query.getResultList();
    }

    public Product getProductByProductId(EntityManager em, Long productId) {
        String jpql = "SELECT p FROM Product p JOIN FETCH p.farmer f WHERE p.id = :productId";
        List<Product> results = em.createQuery(jpql, Product.class)
                .setParameter("productId", productId)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }
}
