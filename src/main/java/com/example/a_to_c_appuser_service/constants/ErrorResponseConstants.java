package com.example.a_to_c_appuser_service.constants;

public class ErrorResponseConstants {


    //Error Constant
    public static final String INCORRECT_PASSWORD = "Login attempt failed: incorrect password for user";
    public static final String INCORRECT_PASSWORD_WITH_FARMER = "The username or password provided is incorrect";

    public static final String INCORRECT_ROLE = "Login attempt failed: incorrect role ";

    //Customer
    public static final String CUSTOMER_NOT_AVAILABLE = "No customer found";
    public static final String CUSTOMER_MOBILE_NUMBER_ALREADY_EXISTS = "Mobile number already taken";


    //Farmer
    public static final String ERROR = "error";
    public static final String USER_ALREADY_EXISTS = "An customer account already exists with the provided credentials.";
    public static final String ADMIN_ALREADY_EXISTS = "An admin account already exists with the provided credentials.";
    public static final String FARMER_ALREADY_EXISTS = "An farmer account already exists with the provided credentials.";
    public static final String REQUIRED_GEO_TAGGING_IMAGE = "Required geo tagging image.";

    public static final String FARMER_NOT_EXISTS = "An farmer account not exists.";
    public static final String PRODUCT_NOT_AVAILABLE = "No product found";
    public static final String FARMER_PROFILE_NOT_AVAILABLE = "No farmer profile found";
    public static final String DELIVERY_BOY_NOT_AVAILABLE = " DeliveryBoy not found";

    public static final String FARMER_NOT_AVAILABLE = "No farmer found";
    public static final String ORDERS_NOT_AVAILABLE = "No orders found";

    public static final String PRODUCT_OUTOF_STOCK = "Product out of stock";
    public static final String FARMER_MOBILE_NUMBER_ALREADY_TAKEN = "This mobile number already taken";

    public static final String ADMIN_NOT_AVAILABLE = "No admin found";

    public static final String ORDER_NOT_FOUND = "Order not found";
    public static final String DELIVERY_BOY_ALREADY_EXISTS = "An delivery-boy account already exists with the provided credentials.";
    public static final String PRODUCT_ALREADY_EXISTS = "This is product is already exists";

    public static final String INVALID_ROLE = "Sign up failed: Invalid role ";
    public static final String LOGIN_FAILED = "Login attempt failed: user not found for input";
    public static final String API_CALL_ERROR = "Error during API call";
    public static final String ERROR_MESSAGE = "ErrorMessage: ";
    public static final String ENTITY_NOT_FOUND_EXCEPTION = "Entity not found.";
    public static final String INVALID_ARGUMENTS_EXCEPTION = "Invalid argument.";
    public static final String NO_RESULT_FOUND_EXCEPTION = "No result found for query.";
    public static final String DATA_INTEGRITY_EXCEPTION = "Data integrity violation.";
    public static final String MALFORMED_JSON_EXCEPTION = "Malformed JSON or request body.";
    public static final String NO_SUCH_ELEMENT_EXCEPTION = "No such element.";
    public static final String CONSTRAINT_VIOLATION_EXCEPTION = "Constraint violation.";
    public static final String ACCESS_DENIED_EXCEPTION = "Access denied.";
    public static final String AUTHENTICATION_FAILED_EXCEPTION = "Authentication failed.";
    public static final String USERNAME_NOT_FOUND_EXCEPTION = "User not found with username: ";
    public static final String ENDPOINT_NOT_FOUND_EXCEPTION = "Endpoint not found";
    public static final String RESOURCE_NOT_FOUND_EXCEPTION = "No static resource ";
    public static final String SERVER_ENCOUNTERED_EXCEPTION = "The server encountered an unexpected state.";
    public static final String REQUESTED_RESOURCE_NOT_FOUND_EXCEPTION =  "Requested resource was not found.";
}
