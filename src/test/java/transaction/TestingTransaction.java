package transaction;

import static org.junit.Assert.assertEquals;

import java.util.List;

import org.activiti.engine.ManagementService;
import org.activiti.engine.ProcessEngine;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.runtime.Job;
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

		runtimeService.startProcessInstanceByKey(PROCESS_KEY);
		assertEquals(1, runtimeService.createProcessInstanceQuery()
				.processDefinitionKey(PROCESS_KEY).count());

		ManagementService managementService = processEngine.getManagementService();
		List<Job> jobs = managementService.createJobQuery().executable().list();
		while (!jobs.isEmpty()) {
			managementService.executeJob(jobs.get(0).getId());
			jobs = managementService.createJobQuery().executable().list();
		}

		assertEquals(0, runtimeService.createProcessInstanceQuery()
				.processDefinitionKey(PROCESS_KEY).count());
	}
}
