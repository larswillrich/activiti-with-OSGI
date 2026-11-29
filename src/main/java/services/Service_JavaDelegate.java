package services;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;

/**
 * Service task that simulates work by printing one dot per second.
 *
 * <p>The simulated duration can be set per process instance with the process
 * variable {@value #DURATION_VARIABLE} (milliseconds). If the variable is not
 * set, {@value #DEFAULT_DURATION_MS} ms are used.
 */
public class Service_JavaDelegate implements JavaDelegate {

	/** Name of the process variable that sets the simulated duration in ms. */
	public static final String DURATION_VARIABLE = "workDurationMs";

	/** Duration used when the process variable is missing. */
	public static final long DEFAULT_DURATION_MS = 5000L;

	private static final long STEP_MS = 1000L;

	@Override
	public void execute(DelegateExecution execution) throws Exception {
		long durationMs = durationOf(execution.getVariable(DURATION_VARIABLE));

		System.out.println("I am the " + execution.getProcessBusinessKey() + "-Service!!!");
		System.out.print("working");
		long remaining = durationMs;
		while (remaining > 0) {
			long step = Math.min(STEP_MS, remaining);
			Thread.sleep(step);
			System.out.print('.');
			remaining -= step;
		}
		System.out.println();
		System.out.println("ready with working....");
	}

	/**
	 * Converts the raw process variable into a duration in milliseconds.
	 *
	 * @param value {@code null}, a {@link Number} or a numeric {@link String}
	 * @return the duration in ms, {@link #DEFAULT_DURATION_MS} for {@code null}
	 * @throws IllegalArgumentException if the value is not a number or is negative
	 */
	public static long durationOf(Object value) {
		if (value == null) {
			return DEFAULT_DURATION_MS;
		}
		long duration;
		if (value instanceof Number) {
			duration = ((Number) value).longValue();
		} else {
			try {
				duration = Long.parseLong(value.toString().trim());
			} catch (NumberFormatException e) {
				throw new IllegalArgumentException(
						DURATION_VARIABLE + " must be a number of milliseconds, was: " + value, e);
			}
		}
		if (duration < 0) {
			throw new IllegalArgumentException(
					DURATION_VARIABLE + " must not be negative, was: " + duration);
		}
		return duration;
	}

}
