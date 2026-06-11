package com.workflow.service;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class WorkflowService {
    private List<Map<String, Object>> currentDiagram = new ArrayList<>();
    private final Map<String, List<Map<String, Object>>> documentStore = new HashMap<>();
    private final Map<String, List<Map<String, Object>>> auditStore = new HashMap<>();

    public WorkflowService() {
        // Initialize default UML diagram nodes with initial positions (without emojis)
        currentDiagram.add(createNode("node-recepcion", "Recepcion de Solicitud", "start", "recepcion", "VER_MODIFICAR", 150, 150));
        currentDiagram.add(createNode("node-legal", "Revision Departamento Legal", "activity", "legal", "ACCESO_COMPLETO", 350, 150));
        currentDiagram.add(createNode("node-tecnica", "Inspeccion Area Tecnica", "activity", "tecnica", "SOLO_VER", 550, 150));
        currentDiagram.add(createNode("node-end", "Fin del Flujo", "end", "recepcion", "SIN_ACCESO", 750, 150));

        // Pre-populate documents for TRM-12345
        List<Map<String, Object>> initialDocs = new ArrayList<>();
        initialDocs.add(createDoc("doc-1", "Contrato_Servicio_Basico.pdf", "application/pdf", 1024500L, "Juan Perez"));
        initialDocs.add(createDoc("doc-2", "Especificacion_Tecnica_Medidor.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", 543200L, "Ana Gomez"));
        documentStore.put("TRM-12345", initialDocs);

        // Pre-populate documents for TRM-12346
        List<Map<String, Object>> initialDocs2 = new ArrayList<>();
        initialDocs2.add(createDoc("doc-3", "Informe_Inspeccion_Fotografica.png", "image/png", 2048000L, "Ing. Carlos Ruiz"));
        documentStore.put("TRM-12346", initialDocs2);

        // Pre-populate audits
        List<Map<String, Object>> initialAudits = new ArrayList<>();
        initialAudits.add(createAudit("1", "CREAR", "Juan Perez", "Subio el documento original"));
        initialAudits.add(createAudit("2", "LEER", "Ana Gomez", "Visualizo el documento"));
        auditStore.put("TRM-12345", initialAudits);

        List<Map<String, Object>> initialAudits2 = new ArrayList<>();
        initialAudits2.add(createAudit("3", "CREAR", "Ing. Carlos Ruiz", "Subio reporte tecnico de campo"));
        auditStore.put("TRM-12346", initialAudits2);
    }

    public List<Map<String, Object>> getDiagram() {
        return currentDiagram;
    }

    public void saveDiagram(List<Map<String, Object>> diagram) {
        this.currentDiagram = diagram;
    }

    public Map<String, List<Map<String, Object>>> getDocumentStore() {
        return documentStore;
    }

    public Map<String, List<Map<String, Object>>> getAuditStore() {
        return auditStore;
    }

    private Map<String, Object> createNode(String id, String name, String type, String department, String documentPermission, int x, int y) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", id);
        node.put("name", name);
        node.put("type", type);
        node.put("department", department);
        node.put("documentPermission", documentPermission);
        node.put("x", x);
        node.put("y", y);
        return node;
    }

    private Map<String, Object> createDoc(String id, String fileName, String contentType, long size, String uploadedBy) {
        Map<String, Object> doc = new HashMap<>();
        doc.put("id", id);
        doc.put("fileName", fileName);
        doc.put("contentType", contentType);
        doc.put("sizeBytes", size);
        doc.put("uploadedBy", uploadedBy);
        doc.put("uploadedAt", new Date().toString());
        return doc;
    }

    private Map<String, Object> createAudit(String id, String action, String userName, String details) {
        Map<String, Object> audit = new HashMap<>();
        audit.put("id", id);
        audit.put("action", action);
        audit.put("userName", userName);
        audit.put("details", details);
        audit.put("timestamp", new Date().toString());
        return audit;
    }
}
