package com.workflow.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.workflow.service.WorkflowService;
import java.util.*;

@RestController
@RequestMapping("/api/workflow")
@CrossOrigin(origins = "*") // Para permitir conexión desde Angular local
public class WorkflowController {

    @Autowired
    private WorkflowService workflowService;

    // Obtener diagrama UML
    @GetMapping("/diagram")
    public List<Map<String, Object>> getDiagram() {
        return workflowService.getDiagram();
    }

    // Guardar diagrama UML
    @PostMapping("/diagram")
    public List<Map<String, Object>> saveDiagram(@RequestBody List<Map<String, Object>> diagram) {
        workflowService.saveDiagram(diagram);
        return workflowService.getDiagram();
    }

    // Simulación de Tareas (Monitor del Asesor)
    @GetMapping("/tasks/{department}")
    public List<Map<String, Object>> getPendingTasks(@PathVariable String department) {
        List<Map<String, Object>> tasks = new ArrayList<>();
        
        if ("legal".equalsIgnoreCase(department)) {
            tasks.add(createMockTask("1", "Revisión de Contrato - Juan Pérez", "ALTA", "Pendiente"));
            tasks.add(createMockTask("2", "Validación de Firmas - Ana Gómez", "MEDIA", "En Proceso"));
        } else if ("tecnica".equalsIgnoreCase(department)) {
            tasks.add(createMockTask("3", "Aprobación Instalación Medidor", "ALTA", "Pendiente"));
        }
        
        return tasks;
    }

    // Guardar Política / Flujo diseñado por IA o Administrador
    @PostMapping("/policy")
    public Map<String, String> savePolicy(@RequestBody Map<String, Object> policyData) {
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Política de Negocio (UML) guardada correctamente");
        return response;
    }

    private Map<String, Object> createNode(String id, String name, String type, String department, String documentPermission) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", id);
        node.put("name", name);
        node.put("type", type);
        node.put("department", department);
        node.put("documentPermission", documentPermission);
        node.put("x", 100);
        node.put("y", 100);
        return node;
    }

    private Map<String, Object> createMockTask(String id, String name, String priority, String status) {
        Map<String, Object> task = new HashMap<>();
        task.put("id", id);
        task.put("name", name);
        task.put("priority", priority);
        task.put("status", status);
        task.put("createdAt", new Date().toString());
        return task;
    }
}
