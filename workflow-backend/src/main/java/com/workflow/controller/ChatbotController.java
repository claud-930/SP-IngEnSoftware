package com.workflow.controller;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/chatbot")
@CrossOrigin(origins = "*")
public class ChatbotController {

    // Memory storage: tramiteId -> list of tracking steps
    private final Map<String, List<Map<String, Object>>> trackingStore = new HashMap<>();

    public ChatbotController() {
        // Default tracking history for TRM-12345
        List<Map<String, Object>> steps = new ArrayList<>();
        steps.add(createStep("Recepción de Solicitud (Llenado por Voz)", "COMPLETADO", new Date().toString()));
        steps.add(createStep("Validación de Datos Básicos", "COMPLETADO", new Date().toString()));
        steps.add(createStep("Revisión Departamento Legal", "PROCESANDO", null));
        steps.add(createStep("Aprobación e Inspección Técnica", "PENDIENTE", null));
        steps.add(createStep("Firma de Contrato y Cierre", "PENDIENTE", null));
        trackingStore.put("TRM-12345", steps);
    }

    @PostMapping("/prompt")
    public Map<String, Object> parsePrompt(@RequestBody Map<String, String> payload) {
        String message = payload.getOrDefault("message", "");
        
        // Simple NLP Simulation heuristic
        String tramiteType = "Solicitud General";
        String clientName = "Juan Pérez (Cliente No Identificado)";
        String address = "No especificada";
        String details = "Solicitud genérica procesada por Chatbot IA.";

        String lowerMsg = message.toLowerCase();

        // 1. Identify Tramite Type
        if (lowerMsg.contains("medidor") || lowerMsg.contains("luz") || lowerMsg.contains("electricidad")) {
            tramiteType = "Instalación Medidor Eléctrico";
            details = "Solicitud de instalación y validación técnica de medidor eléctrico domiciliario.";
        } else if (lowerMsg.contains("nombre") || lowerMsg.contains("apellido") || lowerMsg.contains("identidad")) {
            tramiteType = "Cambio de Nombre / Registro";
            details = "Modificación de datos del cliente titular de la póliza de servicios.";
        } else if (lowerMsg.contains("contrato") || lowerMsg.contains("firma") || lowerMsg.contains("legal")) {
            tramiteType = "Revisión de Contrato Especial";
            details = "Trámite legal para convenios especiales de pago o extensión de servicios.";
        }

        // 2. Extract Client Name (Heuristics based on common spanish prepositions)
        if (lowerMsg.contains("para ")) {
            int index = lowerMsg.indexOf("para ");
            String sub = message.substring(index + 5);
            // Get first two words
            String[] words = sub.split(" ");
            if (words.length >= 2) {
                clientName = capitalize(words[0]) + " " + capitalize(words[1].replaceAll("[^a-zA-Z]", ""));
            } else if (words.length == 1) {
                clientName = capitalize(words[0].replaceAll("[^a-zA-Z]", ""));
            }
        } else if (lowerMsg.contains("cliente ")) {
            int index = lowerMsg.indexOf("cliente ");
            String sub = message.substring(index + 8);
            String[] words = sub.split(" ");
            if (words.length >= 2) {
                clientName = capitalize(words[0]) + " " + capitalize(words[1].replaceAll("[^a-zA-Z]", ""));
            }
        }

        // 3. Extract Address
        if (lowerMsg.contains("calle ")) {
            int index = lowerMsg.indexOf("calle ");
            address = "Calle " + capitalizeWords(message.substring(index + 6));
        } else if (lowerMsg.contains("avenida ")) {
            int index = lowerMsg.indexOf("avenida ");
            address = "Avenida " + capitalizeWords(message.substring(index + 8));
        } else if (lowerMsg.contains("av. ")) {
            int index = lowerMsg.indexOf("av. ");
            address = "Av. " + capitalizeWords(message.substring(index + 4));
        } else if (lowerMsg.contains("dirección ")) {
            int index = lowerMsg.indexOf("dirección ");
            address = capitalizeWords(message.substring(index + 10));
        }

        // Response text
        String responseText = String.format(
                "🎙️ He procesado tu comando de voz/texto. He detectado una solicitud de '%s' para el cliente '%s' en la ubicación '%s'. ¿Está todo correcto para iniciar el trámite?",
                tramiteType, clientName, address
        );

        Map<String, Object> response = new HashMap<>();
        response.put("response", responseText);

        Map<String, String> extracted = new HashMap<>();
        extracted.put("tramiteType", tramiteType);
        extracted.put("clientName", clientName);
        extracted.put("address", address);
        extracted.put("details", details);
        response.put("extractedFields", extracted);

        return response;
    }

    @PostMapping("/start-tramite")
    public Map<String, Object> startTramite(@RequestBody Map<String, String> data) {
        String tramiteId = "TRM-" + (new Random().nextInt(90000) + 10000);
        
        // Setup workflow tracking timeline in memory
        List<Map<String, Object>> steps = new ArrayList<>();
        steps.add(createStep("Recepción de Solicitud (Llenado por Chatbot)", "COMPLETADO", new Date().toString()));
        steps.add(createStep("Validación de Datos (" + data.getOrDefault("clientName", "") + ")", "COMPLETADO", new Date().toString()));
        steps.add(createStep("Inspección en Dirección (" + data.getOrDefault("address", "") + ")", "PROCESANDO", null));
        steps.add(createStep("Aprobación Departamento Legal", "PENDIENTE", null));
        steps.add(createStep("Firma de Contrato y Cierre", "PENDIENTE", null));
        
        trackingStore.put(tramiteId, steps);

        Map<String, Object> res = new HashMap<>();
        res.put("status", "success");
        res.put("tramiteId", tramiteId);
        return res;
    }

    @GetMapping("/tracking/{tramiteId}")
    public List<Map<String, Object>> getTracking(@PathVariable String tramiteId) {
        return trackingStore.getOrDefault(tramiteId, trackingStore.get("TRM-12345"));
    }

    private Map<String, Object> createStep(String name, String status, String timestamp) {
        Map<String, Object> step = new HashMap<>();
        step.put("name", name);
        step.put("status", status);
        if (timestamp != null) {
            step.put("timestamp", timestamp);
        }
        return step;
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return "";
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    private String capitalizeWords(String str) {
        if (str == null || str.isEmpty()) return "";
        String[] words = str.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (w.length() > 0) {
                sb.append(capitalize(w)).append(" ");
            }
        }
        return sb.toString().trim();
    }
}
