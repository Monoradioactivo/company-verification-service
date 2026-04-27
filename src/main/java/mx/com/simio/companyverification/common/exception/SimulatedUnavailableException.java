package mx.com.simio.companyverification.common.exception;

public class SimulatedUnavailableException extends RuntimeException {

  public SimulatedUnavailableException(String source) {
    super("Simulated 503 from " + source + " third-party");
  }
}
