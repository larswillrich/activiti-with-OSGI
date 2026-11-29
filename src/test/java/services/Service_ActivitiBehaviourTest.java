package services;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import org.activiti.engine.impl.pvm.delegate.ActivityExecution;
import org.junit.Test;

/** Unit tests for {@link Service_ActivitiBehaviour}; the engine is replaced by a stub. */
public class Service_ActivitiBehaviourTest {

	@Test
	public void executeCompletesWithBusinessKey() throws Exception {
		new Service_ActivitiBehaviour().execute(activityExecution("order-42"));
	}

	@Test
	public void executeCompletesWithoutBusinessKey() throws Exception {
		new Service_ActivitiBehaviour().execute(activityExecution(null));
	}

	private static ActivityExecution activityExecution(final String businessKey) {
		InvocationHandler handler = new InvocationHandler() {
			@Override
			public Object invoke(Object proxy, Method method, Object[] args) {
				if ("getProcessBusinessKey".equals(method.getName())) {
					return businessKey;
				}
				return null;
			}
		};
		return (ActivityExecution) Proxy.newProxyInstance(
				ActivityExecution.class.getClassLoader(),
				new Class<?>[] { ActivityExecution.class },
				handler);
	}
}
