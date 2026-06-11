package com.workflow.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import com.workflow.service.WorkflowService;
import com.workflow.service.S3Service;
import java.util.*;

@RestController
@RequestMapping("/api/tramites")
@CrossOrigin(origins = "*")
public class DocumentController {

    private final Map<String, List<Map<String, Object>>> documentStore;
    private final Map<String, List<Map<String, Object>>> auditStore;

    @Autowired
    private S3Service s3Service;

    @Autowired
    public DocumentController(WorkflowService workflowService) {
        this.documentStore = workflowService.getDocumentStore();
        this.auditStore = workflowService.getAuditStore();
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
        String key = tramiteId + "_" + docId;
        
        try {
            s3Service.uploadFile(key, file);
        } catch (Exception e) {
            System.err.println("Error al subir archivo: " + e.getMessage());
        }

        Map<String, Object> doc = createDoc(
                docId,
                file.getOriginalFilename(),
                file.getContentType(),
                file.getSize(),
                "Funcionario Demo"
        );
        doc.put("s3Key", key);

        documentStore.computeIfAbsent(tramiteId, k -> new ArrayList<>()).add(doc);

        // Record Audit Log
        Map<String, Object> audit = createAudit(
                UUID.randomUUID().toString(),
                "SUBIR",
                "Funcionario Demo",
                "Subio el archivo " + file.getOriginalFilename() + " en el nodo " + nodeId
        );
        auditStore.computeIfAbsent(tramiteId, k -> new ArrayList<>()).add(audit);

        return doc;
    }

    @GetMapping("/{tramiteId}/documents/{documentId}/download-url")
    public Map<String, String> getDownloadUrl(
            @PathVariable String tramiteId,
            @PathVariable String documentId,
            @RequestParam String nodeId) {

        List<Map<String, Object>> docs = documentStore.getOrDefault(tramiteId, new ArrayList<>());
        String key = null;
        String fileName = "documento.bin";
        for (Map<String, Object> doc : docs) {
            if (documentId.equals(doc.get("id"))) {
                key = (String) doc.get("s3Key");
                fileName = (String) doc.get("fileName");
            }
        }

        if (key == null) {
            key = tramiteId + "_" + documentId;
        }

        String url = s3Service.generatePresignedUrl(key, fileName);

        Map<String, String> response = new HashMap<>();
        response.put("url", url);
        
        // Record Audit Log
        Map<String, Object> audit = createAudit(
                UUID.randomUUID().toString(),
                "DESCARGAR",
                "Funcionario Demo",
                "Solicito URL de descarga para documento " + documentId
        );
        auditStore.computeIfAbsent(tramiteId, k -> new ArrayList<>()).add(audit);

        return response;
    }

    @GetMapping("/local-download/{key}")
    public ResponseEntity<byte[]> downloadLocalFile(@PathVariable String key, @RequestParam String filename) {
        try {
            byte[] fileBytes = s3Service.getLocalFileBytes(key);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
                    .body(fileBytes);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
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
                "Abrio editor colaborativo para documento: " + fileName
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
        String key = null;
        Iterator<Map<String, Object>> it = docs.iterator();
        while (it.hasNext()) {
            Map<String, Object> doc = it.next();
            if (documentId.equals(doc.get("id"))) {
                fileName = (String) doc.get("fileName");
                key = (String) doc.get("s3Key");
                it.remove();
                break;
            }
        }

        if (key != null) {
            s3Service.deleteFile(key);
        } else {
            s3Service.deleteFile(tramiteId + "_" + documentId);
        }

        // Record Audit Log
        Map<String, Object> audit = createAudit(
                UUID.randomUUID().toString(),
                "ELIMINAR",
                "Funcionario Demo",
                "Elimino el archivo " + fileName + " en el nodo " + nodeId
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
