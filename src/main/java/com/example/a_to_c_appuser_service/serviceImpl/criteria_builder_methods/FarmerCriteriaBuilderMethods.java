package com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods;

import com.example.a_to_c_appuser_service.constants.SuccessResponseConstants;
import com.example.a_to_c_appuser_service.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
    public Orders fetchOrder(EntityManager entityManager,Long orderId){
        try {
            return entityManager.createQuery(
                            "SELECT f FROM Orders f WHERE f.id = :id", Orders.class)
                    .setParameter("id", orderId)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
    public Farmer checkIfMobileNumberAlreadyExists(EntityManager entityManager,String mobileNumber){
        try {
            return entityManager.createQuery(
                            "SELECT f FROM Farmer f WHERE f.mobileNumber = :mobileNumber", Farmer.class)
                    .setParameter("mobileNumber", mobileNumber)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
    public List<Orders> fetchProcessingOrdersWithItems(EntityManager entityManager, Long farmerId,String orderStatus) {
        try {

            String jpql = "SELECT DISTINCT o FROM Orders o " +
                    "LEFT JOIN FETCH o.orderItems oi " +
                    "WHERE o.farmer.id = :farmerId " +
                    "AND o.orderStatus = :status " +
                    "ORDER BY o.createdAt ASC";

            return entityManager.createQuery(jpql, Orders.class)
                    .setParameter("farmerId", farmerId)
                    .setParameter("status", orderStatus)
                    .getResultList();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public Orders fetchOrdersByFarmerId(EntityManager entityManager, Long customerId) {
        try {
            String jpql = "SELECT o FROM Orders o WHERE o.customer.id = :customerId";
            return entityManager.createQuery(jpql, Orders.class)
                    .setParameter("customerId", customerId)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }


    public FarmerAccountManagement fetchAccountByFarmerId(EntityManager entityManager, Long farmerId) {
        try {
            String jpql = "SELECT fam FROM FarmerAccountManagement fam WHERE fam.farmer.id = :farmerId";
            return entityManager.createQuery(jpql, FarmerAccountManagement.class)
                    .setParameter("farmerId", farmerId)
                    .getSingleResult(); // fetches exactly one
        } catch (NoResultException e) {
            return null; // no account found
        } catch (Exception e) {
            e.printStackTrace();
            return null; // other exceptions
        }
    }

    public Farmer fetchFarmerById(EntityManager entityManager,Long id){
        try {
        return entityManager.createQuery(
                        "SELECT f FROM Farmer f WHERE f.id = :id", Farmer.class)
                .setParameter("id", id)
                .getSingleResult();
    } catch (Exception e) {
        return null;
    }
    }

    public RoleMapping fetchFarmerId(EntityManager entityManager, Long farmerId) {
        try {
            return entityManager.createQuery(
                            "SELECT f FROM RoleMapping f WHERE f.app_user.user_id = :user_id",
                            RoleMapping.class
                    )
                    .setParameter("user_id", farmerId)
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

    public boolean isFarmerEmailAvailable(EntityManager entityManager, String emailId, String role) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<AppUser> cq = cb.createQuery(AppUser.class);
        Root<AppUser> root = cq.from(AppUser.class);

        Predicate emailPredicate = cb.equal(root.get("emailId"), emailId);
        Predicate rolePredicate  = cb.equal(root.get("role"), role);
        cq.select(root).where(cb.and(emailPredicate, rolePredicate));

        List<AppUser> results = entityManager.createQuery(cq).getResultList();
        return results.isEmpty();
    }

    public List<Farmer> fetchPendingFarmers(EntityManager entityManager, String status) {
       try {
        return entityManager.createQuery(
                        "SELECT f FROM Farmer f WHERE f.status = :status ORDER BY f.createdAt ASC", Farmer.class)
                .setParameter("status", status)
                .getResultList();
    } catch (NoResultException e) {
        return null;
    }
    }


    public Farmer getFarmerByEmail(EntityManager em, String emailId) {
      try {
        String jpql = "SELECT f FROM Farmer f WHERE f.emailId = :emailId";
        return em.createQuery(jpql, Farmer.class)
                .setParameter("emailId", emailId)
                .getSingleResult();
    } catch (Exception e) {
        return null;
    }
    }
    public List<Product> fetchLatestProducts(EntityManager entityManager, String category) {
        try {
            String jpql;
            TypedQuery<Product> query;

            if (!Objects.equals(category, SuccessResponseConstants.CATEGORY)) {
                // ✅ Filter by category if provided
                jpql = "SELECT p FROM Product p WHERE p.category = :category ORDER BY p.createdAt DESC";
                query = entityManager.createQuery(jpql, Product.class);
                query.setParameter("category", category);
            } else {
                // ✅ Get all if category not provided
                jpql = "SELECT p FROM Product p ORDER BY p.createdAt DESC";
                query = entityManager.createQuery(jpql, Product.class);
            }

            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace(); // log properly instead of swallow in real projects
            return new ArrayList<>(); // better to return empty list than null
        }
    }

//    public List<Product> fetchLatestProducts(EntityManager entityManager, String category) {
//        try {
//        String jpql = "SELECT p FROM Product p ORDER BY p.createdAt DESC";
//
//        return entityManager.createQuery(jpql, Product.class).getResultList();
//    } catch (Exception e) {
//        return null;
//    }
//    }

    public List<Product> getProductsByFarmerEmailOrId(EntityManager em, String farmerEmailId, Long farmerId) {
       try {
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
       } catch (Exception e) {
           return null;
       }
    }

    public Product getProductByProductId(EntityManager em, Long productId) {
      try {
        String jpql = "SELECT p FROM Product p JOIN FETCH p.farmer f WHERE p.id = :productId";
        List<Product> results = em.createQuery(jpql, Product.class)
                .setParameter("productId", productId)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    } catch (NoResultException e) {
        return null;
    }
    }
    public Product getProductByProductAndFarmerId(EntityManager em, Long productId, Long farmerId) {
        try {
            String jpql = "SELECT p FROM Product p JOIN FETCH p.farmer f " +
                    "WHERE p.id = :productId AND f.id = :farmerId";

            List<Product> results = em.createQuery(jpql, Product.class)
                    .setParameter("productId", productId)
                    .setParameter("farmerId", farmerId)
                    .getResultList();

            return results.isEmpty() ? null : results.get(0);
        } catch (NoResultException e) {
            return null;
        }
    }

}
