package services;

import org.activiti.engine.impl.bpmn.behavior.AbstractBpmnActivityBehavior;
import org.activiti.engine.impl.pvm.delegate.ActivityExecution;

/**
 * Service task implemented as a low-level {@link org.activiti.engine.impl.pvm.delegate.ActivityBehavior}.
 * It prints the business key of the process instance and then leaves the activity,
 * so the process continues along the default outgoing sequence flow.
 */
public class Service_ActivitiBehaviour extends AbstractBpmnActivityBehavior {

	private static final long serialVersionUID = 1L;

	@Override
	public void execute(ActivityExecution execution) throws Exception {
		System.out.println(greeting(execution.getProcessBusinessKey()));
		leave(execution);
	}

	/**
	 * Text printed for a process instance.
	 *
	 * @param businessKey the business key, may be {@code null}
	 * @return the message including the business key or a placeholder
	 */
	public static String greeting(String businessKey) {
		return "second: " + (businessKey == null ? "(no business key)" : businessKey);
	}

}
