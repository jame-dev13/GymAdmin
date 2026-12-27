package config;

/**
 * Parameterized test data owned by the user feature.
 *
 * Keeping this data next to the feature it documents prevents user tests from
 * depending on tables that belong to other domains.
 */
public interface UserTestDataSource {

   String INVALID_USER_PAGINATION = """
      PAGE,  SIZE
      NULL,  10
      0,     letter
      """;

   String INVALID_USER_IDS = """
      VALUE,   ERROR_CODE
      0,       TYPE_MISMATCH
      -100,    TYPE_MISMATCH
      letters, TYPE_MISMATCH
      NULL,    TYPE_MISMATCH
      """;

   String INVALID_USER_EMAILS = """
      EMAIL,     ERROR_CODE
      @missing,  VALIDATION_OPERATION
      EMPTY,     VALIDATION_OPERATION
      NULL,      VALIDATION_OPERATION
      """;

   String INVALID_USER_BODY_FORMATS = """
      VALUE,   ERROR_CODE
      {NULL},  VALIDATION_OPERATION
      {EMPTY}, VALIDATION_OPERATION
      """;
}
