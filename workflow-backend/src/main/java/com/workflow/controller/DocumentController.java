package com.workflow.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@RestController
@RequestMapping("/api/tramites")
@CrossOrigin(origins = "*")
public class DocumentController {

    // Memory storage: tramiteId -> List of Documents
    private final Map<String, List<Map<String, Object>>> documentStore = new HashMap<>();
    
    // Memory storage for audits: tramiteId -> List of Audit Logs
    private final Map<String, List<Map<String, Object>>> auditStore = new HashMap<>();

    public DocumentController() {
        // Pre-populate TRM-12345
        List<Map<String, Object>> initialDocs = new ArrayList<>();
        initialDocs.add(createDoc("doc-1", "Contrato_Servicio_Basico.pdf", "application/pdf", 1024500L, "Juan Pérez"));
        initialDocs.add(createDoc("doc-2", "Especificacion_Tecnica_Medidor.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", 543200L, "Ana Gómez"));
        documentStore.put("TRM-12345", initialDocs);

        List<Map<String, Object>> initialAudits = new ArrayList<>();
        initialAudits.add(createAudit("1", "CREAR", "Juan Pérez", "Subió el documento original"));
        initialAudits.add(createAudit("2", "LEER", "Ana Gómez", "Visualizó el documento"));
        auditStore.put("TRM-12345", initialAudits);
    }

    @GetMapping("/{tramiteId}/documents")
    public List<Map<String, Object>> listDocuments(@PathVariable String tramiteId, @RequestParam(required = false) String nodeId) {
        return documentStore.getOrDefault(tramiteId, new ArrayList<>());
    }

    @PostMapping("/{tramiteId}/documents")
    public Map<String, Object> uploadDocument(
            @PathVariable String tramiteId,
            @RequestParam("nodeId") String nodeId,
            @RequestParam("file") MultipartFile file) {

        String docId = "doc-" + UUID.randomUUID().toString().substring(0, 8);
        Map<String, Object> doc = createDoc(
                docId,
                file.getOriginalFilename(),
                file.getContentType(),
                file.getSize(),
                "Funcionario Demo"
        );

        documentStore.computeIfAbsent(tramiteId, k -> new ArrayList<>()).add(doc);

        // Record Audit Log
        Map<String, Object> audit = createAudit(
                UUID.randomUUID().toString(),
                "SUBIR",
                "Funcionario Demo",
                "Subió el archivo " + file.getOriginalFilename() + " en el nodo " + nodeId
        );
        auditStore.computeIfAbsent(tramiteId, k -> new ArrayList<>()).add(audit);

        return doc;
    }

    @GetMapping("/{tramiteId}/documents/{documentId}/download-url")
    public Map<String, String> getDownloadUrl(
            @PathVariable String tramiteId,
            @PathVariable String documentId,
            @RequestParam String nodeId) {

        // Return a mock S3 presigned URL
        Map<String, String> response = new HashMap<>();
        response.put("url", "https://s3.us-east-1.amazonaws.com/flowgov-documents/tramites/" + tramiteId + "/" + documentId + "?mock=true");
        
        // Record Audit Log
        Map<String, Object> audit = createAudit(
                UUID.randomUUID().toString(),
                "DESCARGAR",
                "Funcionario Demo",
                "Solicitó URL de descarga para documento " + documentId
        );
        auditStore.computeIfAbsent(tramiteId, k -> new ArrayList<>()).add(audit);

        return response;
    }

    @GetMapping("/{tramiteId}/documents/{documentId}/editor")
    public Map<String, Object> getEditorConfig(
            @PathVariable String tramiteId,
            @PathVariable String documentId,
            @RequestParam String nodeId) {

        List<Map<String, Object>> docs = documentStore.getOrDefault(tramiteId, new ArrayList<>());
        String fileName = "documento.docx";
        String fileType = "docx";
        for (Map<String, Object> doc : docs) {
            if (documentId.equals(doc.get("id"))) {
                fileName = (String) doc.get("fileName");
                fileType = fileName.substring(fileName.lastIndexOf(".") + 1);
            }
        }

        Map<String, Object> config = new HashMap<>();
        config.put("documentServerUrl", "http://localhost:8088");
        config.put("documentKey", documentId + "-key");
        config.put("documentUrl", "http://localhost:8080/api/tramites/download/" + documentId);
        config.put("fileName", fileName);
        config.put("fileType", fileType);
        config.put("mode", "edit");
        config.put("userId", "usr-1");
        config.put("userName", "Funcionario Demo");
        config.put("callbackUrl", "/api/onlyoffice/callback?documentId=" + documentId);

        // Record Audit Log
        Map<String, Object> audit = createAudit(
                UUID.randomUUID().toString(),
                "EDITAR",
                "Funcionario Demo",
                "Abrió editor colaborativo para documento: " + fileName
        );
        auditStore.computeIfAbsent(tramiteId, k -> new ArrayList<>()).add(audit);

        return config;
    }

    @GetMapping("/{tramiteId}/documents/audit")
    public List<Map<String, Object>> getAuditLogs(@PathVariable String tramiteId, @RequestParam(required = false) String nodeId) {
        return auditStore.getOrDefault(tramiteId, new ArrayList<>());
    }

    @DeleteMapping("/{tramiteId}/documents/{documentId}")
    public Map<String, String> deleteDocument(
            @PathVariable String tramiteId,
            @PathVariable String documentId,
            @RequestParam String nodeId) {

        List<Map<String, Object>> docs = documentStore.getOrDefault(tramiteId, new ArrayList<>());
        String fileName = "Desconocido";
        Iterator<Map<String, Object>> it = docs.iterator();
        while (it.hasNext()) {
            Map<String, Object> doc = it.next();
            if (documentId.equals(doc.get("id"))) {
                fileName = (String) doc.get("fileName");
                it.remove();
                break;
            }
        }

        // Record Audit Log
        Map<String, Object> audit = createAudit(
                UUID.randomUUID().toString(),
                "ELIMINAR",
                "Funcionario Demo",
                "Eliminó el archivo " + fileName + " en el nodo " + nodeId
        );
        auditStore.computeIfAbsent(tramiteId, k -> new ArrayList<>()).add(audit);

        Map<String, String> res = new HashMap<>();
        res.put("status", "success");
        return res;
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
