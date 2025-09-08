package com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods;

import com.example.a_to_c_appuser_service.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class UserDetailsCriteriaBuildersMethods {
    public boolean isCustomerEmailAvailable(EntityManager entityManager, String emailId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Customer> cq = cb.createQuery(Customer.class);
        Root<Customer> root = cq.from(Customer.class);
        cq.select(root).where(cb.equal(root.get("emailId"), emailId));
        List<Customer> results = entityManager.createQuery(cq).getResultList();
        return results.isEmpty();
    }
    public boolean isUserEmailAvailable(EntityManager entityManager, String emailId, String role) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<AppUser> cq = cb.createQuery(AppUser.class);
        Root<AppUser> root = cq.from(AppUser.class);

        Predicate emailPredicate = cb.equal(root.get("emailId"), emailId);
        Predicate rolePredicate  = cb.equal(root.get("role"), role);
        cq.select(root).where(cb.and(emailPredicate, rolePredicate));

        List<AppUser> results = entityManager.createQuery(cq).getResultList();
        return results.isEmpty(); // true = available
    }
    public List<Review> getReviewByProductId(EntityManager em, Long productId) {
        try {
            String jpql = "SELECT r FROM Review r " +
                    "JOIN FETCH r.product p " +
                    "JOIN FETCH r.customer c " +
                    "WHERE p.id = :productId";
            return em.createQuery(jpql, Review.class)
                    .setParameter("productId", productId)
                    .getResultList();
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isAdminEmailAvailable(EntityManager entityManager, String emailId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Admin> cq = cb.createQuery(Admin.class);
        Root<Admin> root = cq.from(Admin.class);
        cq.select(root).where(cb.equal(root.get("emailId"), emailId));
        List<Admin> results = entityManager.createQuery(cq).getResultList();
        return results.isEmpty();
    }

    public Admin fetchAdmin(EntityManager entityManager, String emailId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Admin> cq = cb.createQuery(Admin.class);
        Root<Admin> root = cq.from(Admin.class);
        cq.select(root).where(cb.equal(root.get("emailId"), emailId));
        List<Admin> results = entityManager.createQuery(cq).getResultList();
        return entityManager.createQuery(cq).getResultList().stream().findAny().orElse(null);

    }

    public Admin checkAdminPassword(EntityManager entityManager, String emailId){
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Admin> cQ  = cb.createQuery(Admin.class);
        Root<Admin> root = cQ.from(Admin.class);
        cQ.select(root).where(cb.equal(root.get("emailId"),emailId));
        return entityManager.createQuery(cQ).getResultList().stream().findAny().orElse(null);
    }
    public AppUser fetchAppUserById(EntityManager entityManager,Long id){
        try {
            return entityManager.createQuery(
                            "SELECT f FROM AppUser f WHERE f.id = :id", Farmer.class)
                    .setParameter("id", id)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
    public Customer fetchCustomerByEmailId(EntityManager entityManager,String emailId){
        try {
            return entityManager.createQuery(
                            "SELECT f FROM Customer f WHERE f.emailId = :emailId", Customer.class)
                    .setParameter("emailId", emailId)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    public Customer checkMobileNumber(EntityManager entityManager,String mobileNumber){
        try {
            return entityManager.createQuery(
                            "SELECT f FROM Customer f WHERE f.mobileNumber = :mobileNumber", Customer.class)
                    .setParameter("mobileNumber", mobileNumber)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    public Customer fetchCustomerById(EntityManager entityManager,Long Id){
        try {
            return entityManager.createQuery(
                            "SELECT f FROM Customer f WHERE f.Id = :Id", Customer.class)
                    .setParameter("Id", Id)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
    public AppUser checkPassword(EntityManager entityManager, String emailId,String role){
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<AppUser> cQ  = cb.createQuery(AppUser.class);
        Root<AppUser> root = cQ.from(AppUser.class);
        Predicate emailPredicate = cb.equal(root.get("emailId"), emailId);
        Predicate rolePredicate  = cb.equal(root.get("role"), role);
        cQ.select(root).where(cb.and(emailPredicate, rolePredicate));

//        cQ.select(root).where(cb.equal(root.get("emailId"),emailId));
        return entityManager.createQuery(cQ).getResultList().stream().findAny().orElse(null);
    }
    public AppUser loadByUserName(EntityManager entityManager, String emailId){
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<AppUser> cQ  = cb.createQuery(AppUser.class);
        Root<AppUser> root = cQ.from(AppUser.class);
        cQ.select(root).where(cb.equal(root.get("emailId"),emailId));
//        return entityManager.createQuery(cQ).getSingleResult();
        return entityManager.createQuery(cQ).getResultList().stream().findAny().orElse(null);

    }

    public RoleMaster getByRole(EntityManager entityManager, String role){
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<RoleMaster> cQ  = cb.createQuery(RoleMaster.class);
        Root<RoleMaster> root = cQ.from(RoleMaster.class);
        cQ.select(root).where(cb.equal(root.get("roleName"),role));
        return entityManager.createQuery(cQ).getResultList().stream().findAny().orElse(null);
    }

}
