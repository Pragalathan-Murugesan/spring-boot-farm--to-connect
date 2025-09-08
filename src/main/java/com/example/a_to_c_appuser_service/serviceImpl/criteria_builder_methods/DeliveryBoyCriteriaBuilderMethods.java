package com.example.a_to_c_appuser_service.serviceImpl.criteria_builder_methods;

import com.example.a_to_c_appuser_service.entity.DeliveryBoyProfile;
import com.example.a_to_c_appuser_service.entity.Farmer;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

@Component
public class DeliveryBoyCriteriaBuilderMethods {

    public DeliveryBoyProfile fetchDeliveryBoyByEmail(EntityManager em, String emailId) {
        try {
            String jpql = "SELECT f FROM DeliveryBoyProfile f WHERE f.emailId = :emailId";
            return em.createQuery(jpql, DeliveryBoyProfile.class)
                    .setParameter("emailId", emailId)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
}
