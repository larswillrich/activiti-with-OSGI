package transaction;

import static org.junit.Assert.assertEquals;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.activiti.engine.ManagementService;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.runtime.Job;
import services.Service_JavaDelegate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * Deploys the sample BPMN process, starts it and executes all async jobs
 * manually (the job executor is switched off in activiti-context.xml).
 * The test fails if the process does not run to completion.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration("activiti-context.xml")
public class TestingTransaction extends AbstractTest {

	private static final String PROCESS_KEY = "myProcess";

	@Autowired
	private RuntimeService runtimeService;

	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private ProcessEngine processEngine;

	@Test
	public void processRunsToCompletion() {
		repositoryService.createDeployment()
				.addClasspathResource("diagrams/MyProcess.bpmn20.xml").deploy();
		assertEquals(1, repositoryService.createProcessDefinitionQuery()
				.processDefinitionKey(PROCESS_KEY).count());

		Map<String, Object> variables = new HashMap<String, Object>();
		variables.put(Service_JavaDelegate.DURATION_VARIABLE, 0);
		runtimeService.startProcessInstanceByKey(PROCESS_KEY, variables);
		assertEquals(1, runtimeService.createProcessInstanceQuery()
				.processDefinitionKey(PROCESS_KEY).count());

		ManagementService managementService = processEngine.getManagementService();
		int executedJobs = 0;
		List<Job> jobs = managementService.createJobQuery().executable().list();
		while (!jobs.isEmpty()) {
			managementService.executeJob(jobs.get(0).getId());
			executedJobs++;
			jobs = managementService.createJobQuery().executable().list();
		}

		// Only the async task "first_top" creates a job.
		assertEquals(1, executedJobs);
		assertEquals(0, runtimeService.createProcessInstanceQuery()
				.processDefinitionKey(PROCESS_KEY).count());
	}
}
