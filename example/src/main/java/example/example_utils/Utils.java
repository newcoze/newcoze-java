package example.example_utils;

import com.newcoze.openapi.service.auth.TokenAuth;
import com.newcoze.openapi.service.service.NewcozeAPI;

public class Utils {
  /** The SDK does not embed any endpoint: the base url has to be set explicitly. */
  public static String getBaseURL() {
    String baseURL = System.getenv("NEWCOZE_API_BASE");
    if (baseURL == null || baseURL.isEmpty()) {
      throw new IllegalArgumentException(
          "NEWCOZE_API_BASE is required: the SDK does not embed any endpoint");
    }
    return baseURL;
  }

  public static NewcozeAPI getNewcozeAPIFromEnv() {
    String token = System.getenv("NEWCOZE_API_TOKEN");
    return new NewcozeAPI.Builder().auth(new TokenAuth(token)).baseURL(getBaseURL()).build();
  }
}
