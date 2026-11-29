package services;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Unit tests for {@link Service_ActivitiBehaviour}. The message is checked without an engine;
 * leaving the activity is covered by the process test in {@code transaction.TestingTransaction}.
 */
public class Service_ActivitiBehaviourTest {

	@Test
	public void greetingContainsBusinessKey() {
		assertEquals("second: order-42", Service_ActivitiBehaviour.greeting("order-42"));
	}

	@Test
	public void greetingWithoutBusinessKeyUsesPlaceholder() {
		assertEquals("second: (no business key)", Service_ActivitiBehaviour.greeting(null));
	}
}
