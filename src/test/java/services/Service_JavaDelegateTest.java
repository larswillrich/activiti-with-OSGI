package services;

import static org.junit.Assert.assertEquals;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import org.activiti.engine.delegate.DelegateExecution;
import org.junit.Test;

/** Unit tests for the duration handling of {@link Service_JavaDelegate}; no engine needed. */
public class Service_JavaDelegateTest {

	@Test
	public void missingVariableUsesDefaultDuration() {
		assertEquals(Service_JavaDelegate.DEFAULT_DURATION_MS, Service_JavaDelegate.durationOf(null));
	}

	@Test
	public void numbersAndNumericStringsAreAcceptedAsMilliseconds() {
		assertEquals(0L, Service_JavaDelegate.durationOf(0));
		assertEquals(250L, Service_JavaDelegate.durationOf(250L));
		assertEquals(1500L, Service_JavaDelegate.durationOf(" 1500 "));
	}

	@Test(expected = IllegalArgumentException.class)
	public void negativeDurationIsRejected() {
		Service_JavaDelegate.durationOf(-1);
	}

	@Test(expected = IllegalArgumentException.class)
	public void nonNumericDurationIsRejected() {
		Service_JavaDelegate.durationOf("five seconds");
	}

	@Test
	public void executeWithZeroDurationFinishesWithoutWaiting() throws Exception {
		Map<String, Object> variables = new HashMap<String, Object>();
		variables.put(Service_JavaDelegate.DURATION_VARIABLE, 0);

		new Service_JavaDelegate().execute(delegateExecution("order-42", variables));
	}

	/** Stub that answers the two methods used by the service; everything else returns null. */
	static DelegateExecution delegateExecution(final String businessKey, final Map<String, Object> variables) {
		InvocationHandler handler = new InvocationHandler() {
			@Override
			public Object invoke(Object proxy, Method method, Object[] args) {
				if ("getProcessBusinessKey".equals(method.getName())) {
					return businessKey;
				}
				if ("getVariable".equals(method.getName()) && args != null && args.length == 1) {
					return variables.get(args[0]);
				}
				return null;
			}
		};
		return (DelegateExecution) Proxy.newProxyInstance(
				DelegateExecution.class.getClassLoader(),
				new Class<?>[] { DelegateExecution.class },
				handler);
	}
}
