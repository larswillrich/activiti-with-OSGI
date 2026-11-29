package services;

import org.activiti.engine.impl.pvm.delegate.ActivityBehavior;
import org.activiti.engine.impl.pvm.delegate.ActivityExecution;

/**
 * Service task implemented as a low-level {@link ActivityBehavior}. It prints
 * the business key of the process instance and completes immediately.
 */
public class Service_ActivitiBehaviour implements ActivityBehavior {

	@Override
	public void execute(ActivityExecution arg0) throws Exception {
		String businessKey = arg0.getProcessBusinessKey();
		System.out.println("second: " + (businessKey == null ? "(no business key)" : businessKey));
	}

}
