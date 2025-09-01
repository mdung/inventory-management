package com.inventory.common.infrastructure.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ComplexWorkflowService {
    
    private final Map<String, WorkflowInstance> activeWorkflows = new ConcurrentHashMap<>();
    private final Map<String, WorkflowTemplate> workflowTemplates = new ConcurrentHashMap<>();
    private final Map<String, List<WorkflowHistory>> workflowHistory = new ConcurrentHashMap<>();
    private final Map<String, ApprovalChain> approvalChains = new ConcurrentHashMap<>();
    
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(3);
    
    /**
     * Workflow instance representing a running workflow
     */
    public static class WorkflowInstance {
        private String id;
        private String templateId;
        private String tenantId;
        private String initiatorId;
        private WorkflowStatus status;
        private Map<String, Object> context;
        private List<WorkflowStep> steps;
        private LocalDateTime startedAt;
        private LocalDateTime completedAt;
        private String currentStepId;
        private Map<String, Object> variables;
        
        // Constructors, getters, setters
        public WorkflowInstance() {}
        
        public WorkflowInstance(String id, String templateId, String tenantId, String initiatorId) {
            this.id = id;
            this.templateId = templateId;
            this.tenantId = tenantId;
            this.initiatorId = initiatorId;
            this.status = WorkflowStatus.RUNNING;
            this.context = new HashMap<>();
            this.steps = new ArrayList<>();
            this.startedAt = LocalDateTime.now();
            this.variables = new HashMap<>();
        }
        
        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getTemplateId() { return templateId; }
        public void setTemplateId(String templateId) { this.templateId = templateId; }
        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }
        public String getInitiatorId() { return initiatorId; }
        public void setInitiatorId(String initiatorId) { this.initiatorId = initiatorId; }
        public WorkflowStatus getStatus() { return status; }
        public void setStatus(WorkflowStatus status) { this.status = status; }
        public Map<String, Object> getContext() { return context; }
        public void setContext(Map<String, Object> context) { this.context = context; }
        public List<WorkflowStep> getSteps() { return steps; }
        public void setSteps(List<WorkflowStep> steps) { this.steps = steps; }
        public LocalDateTime getStartedAt() { return startedAt; }
        public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
        public LocalDateTime getCompletedAt() { return completedAt; }
        public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
        public String getCurrentStepId() { return currentStepId; }
        public void setCurrentStepId(String currentStepId) { this.currentStepId = currentStepId; }
        public Map<String, Object> getVariables() { return variables; }
        public void setVariables(Map<String, Object> variables) { this.variables = variables; }
    }
    
    /**
     * Workflow step representing a single step in the workflow
     */
    public static class WorkflowStep {
        private String id;
        private String name;
        private StepType type;
        private StepStatus status;
        private String assigneeId;
        private LocalDateTime assignedAt;
        private LocalDateTime completedAt;
        private Map<String, Object> data;
        private List<String> dependencies;
        private Map<String, Object> conditions;
        
        public WorkflowStep() {}
        
        public WorkflowStep(String id, String name, StepType type) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.status = StepStatus.PENDING;
            this.data = new HashMap<>();
            this.dependencies = new ArrayList<>();
            this.conditions = new HashMap<>();
        }
        
        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public StepType getType() { return type; }
        public void setType(StepType type) { this.type = type; }
        public StepStatus getStatus() { return status; }
        public void setStatus(StepStatus status) { this.status = status; }
        public String getAssigneeId() { return assigneeId; }
        public void setAssigneeId(String assigneeId) { this.assigneeId = assigneeId; }
        public LocalDateTime getAssignedAt() { return assignedAt; }
        public void setAssignedAt(LocalDateTime assignedAt) { this.assignedAt = assignedAt; }
        public LocalDateTime getCompletedAt() { return completedAt; }
        public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
        public Map<String, Object> getData() { return data; }
        public void setData(Map<String, Object> data) { this.data = data; }
        public List<String> getDependencies() { return dependencies; }
        public void setDependencies(List<String> dependencies) { this.dependencies = dependencies; }
        public Map<String, Object> getConditions() { return conditions; }
        public void setConditions(Map<String, Object> conditions) { this.conditions = conditions; }
    }
    
    /**
     * Workflow template defining the structure of workflows
     */
    public static class WorkflowTemplate {
        private String id;
        private String name;
        private String description;
        private String tenantId;
        private List<WorkflowStep> steps;
        private Map<String, Object> defaultVariables;
        private List<String> requiredRoles;
        private boolean active;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        
        public WorkflowTemplate() {}
        
        public WorkflowTemplate(String id, String name, String description, String tenantId) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.tenantId = tenantId;
            this.steps = new ArrayList<>();
            this.defaultVariables = new HashMap<>();
            this.requiredRoles = new ArrayList<>();
            this.active = true;
            this.createdAt = LocalDateTime.now();
            this.updatedAt = LocalDateTime.now();
        }
        
        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }
        public List<WorkflowStep> getSteps() { return steps; }
        public void setSteps(List<WorkflowStep> steps) { this.steps = steps; }
        public Map<String, Object> getDefaultVariables() { return defaultVariables; }
        public void setDefaultVariables(Map<String, Object> defaultVariables) { this.defaultVariables = defaultVariables; }
        public List<String> getRequiredRoles() { return requiredRoles; }
        public void setRequiredRoles(List<String> requiredRoles) { this.requiredRoles = requiredRoles; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        public LocalDateTime getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    }
    
    /**
     * Approval chain for multi-level approvals
     */
    public static class ApprovalChain {
        private String id;
        private String name;
        private String tenantId;
        private List<ApprovalLevel> levels;
        private ApprovalStatus status;
        private String currentLevelId;
        private LocalDateTime startedAt;
        private LocalDateTime completedAt;
        
        public ApprovalChain() {}
        
        public ApprovalChain(String id, String name, String tenantId) {
            this.id = id;
            this.name = name;
            this.tenantId = tenantId;
            this.levels = new ArrayList<>();
            this.status = ApprovalStatus.PENDING;
            this.startedAt = LocalDateTime.now();
        }
        
        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }
        public List<ApprovalLevel> getLevels() { return levels; }
        public void setLevels(List<ApprovalLevel> levels) { this.levels = levels; }
        public ApprovalStatus getStatus() { return status; }
        public void setStatus(ApprovalStatus status) { this.status = status; }
        public String getCurrentLevelId() { return currentLevelId; }
        public void setCurrentLevelId(String currentLevelId) { this.currentLevelId = currentLevelId; }
        public LocalDateTime getStartedAt() { return startedAt; }
        public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
        public LocalDateTime getCompletedAt() { return completedAt; }
        public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    }
    
    /**
     * Approval level within an approval chain
     */
    public static class ApprovalLevel {
        private String id;
        private String name;
        private int sequence;
        private List<String> approverIds;
        private ApprovalType type;
        private boolean required;
        private LocalDateTime deadline;
        
        public ApprovalLevel() {}
        
        public ApprovalLevel(String id, String name, int sequence, ApprovalType type) {
            this.id = id;
            this.name = name;
            this.sequence = sequence;
            this.type = type;
            this.approverIds = new ArrayList<>();
            this.required = true;
        }
        
        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getSequence() { return sequence; }
        public void setSequence(int sequence) { this.sequence = sequence; }
        public List<String> getApproverIds() { return approverIds; }
        public void setApproverIds(List<String> approverIds) { this.approverIds = approverIds; }
        public ApprovalType getType() { return type; }
        public void setType(ApprovalType type) { this.type = type; }
        public boolean isRequired() { return required; }
        public void setRequired(boolean required) { this.required = required; }
        public LocalDateTime getDeadline() { return deadline; }
        public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }
    }
    
    /**
     * Workflow history for audit trail
     */
    public static class WorkflowHistory {
        private String id;
        private String workflowId;
        private String stepId;
        private String action;
        private String userId;
        private LocalDateTime timestamp;
        private Map<String, Object> data;
        private String comments;
        
        public WorkflowHistory() {}
        
        public WorkflowHistory(String id, String workflowId, String stepId, String action, String userId) {
            this.id = id;
            this.workflowId = workflowId;
            this.stepId = stepId;
            this.action = action;
            this.userId = userId;
            this.timestamp = LocalDateTime.now();
            this.data = new HashMap<>();
        }
        
        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getWorkflowId() { return workflowId; }
        public void setWorkflowId(String workflowId) { this.workflowId = workflowId; }
        public String getStepId() { return stepId; }
        public void setStepId(String stepId) { this.stepId = stepId; }
        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
        public Map<String, Object> getData() { return data; }
        public void setData(Map<String, Object> data) { this.data = data; }
        public String getComments() { return comments; }
        public void setComments(String comments) { this.comments = comments; }
    }
    
    // Enums
    public enum WorkflowStatus {
        RUNNING, COMPLETED, FAILED, CANCELLED, SUSPENDED
    }
    
    public enum StepStatus {
        PENDING, IN_PROGRESS, COMPLETED, FAILED, SKIPPED
    }
    
    public enum StepType {
        TASK, APPROVAL, DECISION, NOTIFICATION, INTEGRATION, MANUAL
    }
    
    public enum ApprovalStatus {
        PENDING, APPROVED, REJECTED, CANCELLED
    }
    
    public enum ApprovalType {
        ANY, ALL, MAJORITY, SEQUENTIAL
    }
    
    /**
     * Start a new workflow instance
     */
    public WorkflowInstance startWorkflow(String templateId, String tenantId, String initiatorId, Map<String, Object> context) {
        WorkflowTemplate template = workflowTemplates.get(templateId);
        if (template == null || !template.isActive()) {
            throw new IllegalArgumentException("Invalid or inactive workflow template: " + templateId);
        }
        
        String workflowId = UUID.randomUUID().toString();
        WorkflowInstance instance = new WorkflowInstance(workflowId, templateId, tenantId, initiatorId);
        
        // Copy template steps
        instance.setSteps(template.getSteps().stream()
                .map(this::cloneStep)
                .collect(Collectors.toList()));
        
        // Set default variables
        instance.setVariables(new HashMap<>(template.getDefaultVariables()));
        
        // Set context
        instance.setContext(context);
        
        // Set first step as current
        if (!instance.getSteps().isEmpty()) {
            instance.setCurrentStepId(instance.getSteps().get(0).getId());
        }
        
        activeWorkflows.put(workflowId, instance);
        
        // Add to history
        addWorkflowHistory(workflowId, "START", initiatorId, "Workflow started", context);
        
        log.info("Started workflow: {} (template: {}, tenant: {}, initiator: {})", 
                workflowId, templateId, tenantId, initiatorId);
        
        return instance;
    }
    
    /**
     * Execute a workflow step
     */
    public boolean executeStep(String workflowId, String stepId, String userId, Map<String, Object> stepData) {
        WorkflowInstance workflow = activeWorkflows.get(workflowId);
        if (workflow == null) {
            throw new IllegalArgumentException("Workflow not found: " + workflowId);
        }
        
        WorkflowStep step = workflow.getSteps().stream()
                .filter(s -> s.getId().equals(stepId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Step not found: " + stepId));
        
        if (step.getStatus() != StepStatus.PENDING && step.getStatus() != StepStatus.IN_PROGRESS) {
            throw new IllegalStateException("Step cannot be executed: " + step.getStatus());
        }
        
        // Check dependencies
        if (!areDependenciesMet(workflow, step)) {
            throw new IllegalStateException("Step dependencies not met: " + stepId);
        }
        
        // Execute step based on type
        boolean success = executeStepByType(workflow, step, userId, stepData);
        
        if (success) {
            step.setStatus(StepStatus.COMPLETED);
            step.setCompletedAt(LocalDateTime.now());
            
            // Add to history
            addWorkflowHistory(workflowId, stepId, userId, "Step completed", stepData);
            
            // Move to next step or complete workflow
            moveToNextStep(workflow);
            
            log.info("Step executed successfully: {} in workflow: {}", stepId, workflowId);
        } else {
            step.setStatus(StepStatus.FAILED);
            addWorkflowHistory(workflowId, stepId, userId, "Step failed", stepData);
            log.error("Step execution failed: {} in workflow: {}", stepId, workflowId);
        }
        
        return success;
    }
    
    /**
     * Create approval chain
     */
    public ApprovalChain createApprovalChain(String name, String tenantId, List<ApprovalLevel> levels) {
        String chainId = UUID.randomUUID().toString();
        ApprovalChain chain = new ApprovalChain(chainId, name, tenantId);
        chain.setLevels(levels);
        chain.setCurrentLevelId(levels.isEmpty() ? null : levels.get(0).getId());
        
        approvalChains.put(chainId, chain);
        
        log.info("Created approval chain: {} (tenant: {})", chainId, tenantId);
        return chain;
    }
    
    /**
     * Process approval
     */
    public boolean processApproval(String chainId, String levelId, String approverId, boolean approved, String comments) {
        ApprovalChain chain = approvalChains.get(chainId);
        if (chain == null) {
            throw new IllegalArgumentException("Approval chain not found: " + chainId);
        }
        
        ApprovalLevel level = chain.getLevels().stream()
                .filter(l -> l.getId().equals(levelId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Approval level not found: " + levelId));
        
        if (!level.getApproverIds().contains(approverId)) {
            throw new IllegalArgumentException("User not authorized to approve at this level: " + approverId);
        }
        
        if (approved) {
            // Move to next level or complete
            if (isLastLevel(chain, level)) {
                chain.setStatus(ApprovalStatus.APPROVED);
                chain.setCompletedAt(LocalDateTime.now());
                log.info("Approval chain completed: {}", chainId);
            } else {
                moveToNextApprovalLevel(chain, level);
            }
        } else {
            chain.setStatus(ApprovalStatus.REJECTED);
            chain.setCompletedAt(LocalDateTime.now());
            log.info("Approval chain rejected: {}", chainId);
        }
        
        return approved;
    }
    
    /**
     * Get workflow status
     */
    public Map<String, Object> getWorkflowStatus(String workflowId) {
        WorkflowInstance workflow = activeWorkflows.get(workflowId);
        if (workflow == null) {
            throw new IllegalArgumentException("Workflow not found: " + workflowId);
        }
        
        Map<String, Object> status = new HashMap<>();
        status.put("id", workflow.getId());
        status.put("status", workflow.getStatus());
        status.put("currentStep", workflow.getCurrentStepId());
        status.put("progress", calculateProgress(workflow));
        status.put("startedAt", workflow.getStartedAt());
        status.put("completedAt", workflow.getCompletedAt());
        status.put("steps", workflow.getSteps().stream()
                .map(this::stepToMap)
                .collect(Collectors.toList()));
        
        return status;
    }
    
    /**
     * Get workflow history
     */
    public List<WorkflowHistory> getWorkflowHistory(String workflowId) {
        return workflowHistory.getOrDefault(workflowId, new ArrayList<>());
    }
    
    // Private helper methods
    
    private WorkflowStep cloneStep(WorkflowStep original) {
        WorkflowStep clone = new WorkflowStep(original.getId(), original.getName(), original.getType());
        clone.setDependencies(new ArrayList<>(original.getDependencies()));
        clone.setConditions(new HashMap<>(original.getConditions()));
        return clone;
    }
    
    private boolean areDependenciesMet(WorkflowInstance workflow, WorkflowStep step) {
        if (step.getDependencies().isEmpty()) {
            return true;
        }
        
        return step.getDependencies().stream()
                .allMatch(depId -> workflow.getSteps().stream()
                        .anyMatch(s -> s.getId().equals(depId) && s.getStatus() == StepStatus.COMPLETED));
    }
    
    private boolean executeStepByType(WorkflowInstance workflow, WorkflowStep step, String userId, Map<String, Object> stepData) {
        switch (step.getType()) {
            case TASK:
                return executeTaskStep(workflow, step, userId, stepData);
            case APPROVAL:
                return executeApprovalStep(workflow, step, userId, stepData);
            case DECISION:
                return executeDecisionStep(workflow, step, userId, stepData);
            case NOTIFICATION:
                return executeNotificationStep(workflow, step, userId, stepData);
            case INTEGRATION:
                return executeIntegrationStep(workflow, step, userId, stepData);
            case MANUAL:
                return executeManualStep(workflow, step, userId, stepData);
            default:
                log.warn("Unknown step type: {}", step.getType());
                return false;
        }
    }
    
    private boolean executeTaskStep(WorkflowInstance workflow, WorkflowStep step, String userId, Map<String, Object> stepData) {
        // Simulate task execution
        step.setAssigneeId(userId);
        step.setAssignedAt(LocalDateTime.now());
        
        // Add step data to workflow variables
        if (stepData != null) {
            workflow.getVariables().putAll(stepData);
        }
        
        return true;
    }
    
    private boolean executeApprovalStep(WorkflowInstance workflow, WorkflowStep step, String userId, Map<String, Object> stepData) {
        // Simulate approval step
        step.setAssigneeId(userId);
        step.setAssignedAt(LocalDateTime.now());
        
        // Check if approval is required
        if (stepData != null && stepData.containsKey("autoApprove") && (Boolean) stepData.get("autoApprove")) {
            return true;
        }
        
        // For manual approval, mark as in progress
        step.setStatus(StepStatus.IN_PROGRESS);
        return false; // Not completed until approved
    }
    
    private boolean executeDecisionStep(WorkflowInstance workflow, WorkflowStep step, String userId, Map<String, Object> stepData) {
        // Simulate decision logic
        if (stepData != null && stepData.containsKey("decision")) {
            String decision = (String) stepData.get("decision");
            workflow.getVariables().put("decision_" + step.getId(), decision);
            return true;
        }
        return false;
    }
    
    private boolean executeNotificationStep(WorkflowInstance workflow, WorkflowStep step, String userId, Map<String, Object> stepData) {
        // Simulate notification sending
        log.info("Sending notification for step: {} in workflow: {}", step.getId(), workflow.getId());
        return true;
    }
    
    private boolean executeIntegrationStep(WorkflowInstance workflow, WorkflowStep step, String userId, Map<String, Object> stepData) {
        // Simulate external system integration
        log.info("Executing integration for step: {} in workflow: {}", step.getId(), workflow.getId());
        return true;
    }
    
    private boolean executeManualStep(WorkflowInstance workflow, WorkflowStep step, String userId, Map<String, Object> stepData) {
        // Manual steps require user intervention
        step.setAssigneeId(userId);
        step.setAssignedAt(LocalDateTime.now());
        step.setStatus(StepStatus.IN_PROGRESS);
        return false;
    }
    
    private void moveToNextStep(WorkflowInstance workflow) {
        List<WorkflowStep> steps = workflow.getSteps();
        int currentIndex = -1;
        
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).getId().equals(workflow.getCurrentStepId())) {
                currentIndex = i;
                break;
            }
        }
        
        if (currentIndex >= 0 && currentIndex < steps.size() - 1) {
            // Move to next step
            workflow.setCurrentStepId(steps.get(currentIndex + 1).getId());
        } else {
            // Workflow completed
            workflow.setStatus(WorkflowStatus.COMPLETED);
            workflow.setCompletedAt(LocalDateTime.now());
            workflow.setCurrentStepId(null);
            
            // Remove from active workflows
            activeWorkflows.remove(workflow.getId());
            
            log.info("Workflow completed: {}", workflow.getId());
        }
    }
    
    private boolean isLastLevel(ApprovalChain chain, ApprovalLevel level) {
        return chain.getLevels().indexOf(level) == chain.getLevels().size() - 1;
    }
    
    private void moveToNextApprovalLevel(ApprovalChain chain, ApprovalLevel currentLevel) {
        int currentIndex = chain.getLevels().indexOf(currentLevel);
        if (currentIndex < chain.getLevels().size() - 1) {
            ApprovalLevel nextLevel = chain.getLevels().get(currentIndex + 1);
            chain.setCurrentLevelId(nextLevel.getId());
        }
    }
    
    private double calculateProgress(WorkflowInstance workflow) {
        if (workflow.getSteps().isEmpty()) {
            return 0.0;
        }
        
        long completedSteps = workflow.getSteps().stream()
                .filter(step -> step.getStatus() == StepStatus.COMPLETED)
                .count();
        
        return (double) completedSteps / workflow.getSteps().size() * 100.0;
    }
    
    private Map<String, Object> stepToMap(WorkflowStep step) {
        Map<String, Object> stepMap = new HashMap<>();
        stepMap.put("id", step.getId());
        stepMap.put("name", step.getName());
        stepMap.put("type", step.getType());
        stepMap.put("status", step.getStatus());
        stepMap.put("assigneeId", step.getAssigneeId());
        stepMap.put("assignedAt", step.getAssignedAt());
        stepMap.put("completedAt", step.getCompletedAt());
        return stepMap;
    }
    
    private void addWorkflowHistory(String workflowId, String stepId, String userId, String action, Map<String, Object> data) {
        String historyId = UUID.randomUUID().toString();
        WorkflowHistory history = new WorkflowHistory(historyId, workflowId, stepId, action, userId);
        history.setData(data != null ? new HashMap<>(data) : new HashMap<>());
        
        workflowHistory.computeIfAbsent(workflowId, k -> new ArrayList<>()).add(history);
    }
    
    /**
     * Initialize default workflow templates
     */
    public void initializeDefaultTemplates() {
        // Purchase Order Approval Workflow
        WorkflowTemplate poTemplate = new WorkflowTemplate("PO_APPROVAL", "Purchase Order Approval", 
                "Standard purchase order approval workflow", "default");
        
        WorkflowStep step1 = new WorkflowStep("REVIEW", "Review PO", StepType.TASK);
        WorkflowStep step2 = new WorkflowStep("MANAGER_APPROVAL", "Manager Approval", StepType.APPROVAL);
        WorkflowStep step3 = new WorkflowStep("FINANCE_APPROVAL", "Finance Approval", StepType.APPROVAL);
        WorkflowStep step4 = new WorkflowStep("PROCESS", "Process Order", StepType.INTEGRATION);
        
        step2.getDependencies().add("REVIEW");
        step3.getDependencies().add("MANAGER_APPROVAL");
        step4.getDependencies().add("FINANCE_APPROVAL");
        
        poTemplate.getSteps().addAll(Arrays.asList(step1, step2, step3, step4));
        poTemplate.getRequiredRoles().addAll(Arrays.asList("PURCHASING_USER", "MANAGER", "FINANCE_USER"));
        
        workflowTemplates.put("PO_APPROVAL", poTemplate);
        
        log.info("Initialized default workflow templates");
    }
    
    /**
     * Get all active workflows for a tenant
     */
    public List<WorkflowInstance> getActiveWorkflows(String tenantId) {
        return activeWorkflows.values().stream()
                .filter(w -> w.getTenantId().equals(tenantId))
                .collect(Collectors.toList());
    }
    
    /**
     * Get workflow templates for a tenant
     */
    public List<WorkflowTemplate> getWorkflowTemplates(String tenantId) {
        return workflowTemplates.values().stream()
                .filter(t -> t.getTenantId().equals(tenantId) || "default".equals(t.getTenantId()))
                .collect(Collectors.toList());
    }
}


