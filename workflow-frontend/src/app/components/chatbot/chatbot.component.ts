import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export interface ChatMessage {
  sender: 'user' | 'bot';
  text: string;
  timestamp: Date;
}

export interface ExtractedFields {
  tramiteType?: string;
  clientName?: string;
  address?: string;
  details?: string;
}

export interface TrackingStep {
  name: string;
  status: 'PENDIENTE' | 'PROCESANDO' | 'COMPLETADO';
  timestamp?: string;
}

@Component({
  selector: 'app-chatbot',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './chatbot.component.html',
  styleUrl: './chatbot.component.css'
})
export class ChatbotComponent implements OnInit {
  isOpen = false;
  activeTab: 'chat' | 'tracking' = 'chat';
  messages: ChatMessage[] = [];
  userInput = '';
  isRecording = false;
  loading = false;

  // Extracted fields to confirm and fill
  extractedData: ExtractedFields | null = null;
  confirmedTramiteId: string | null = null;
  trackingSteps: TrackingStep[] = [];

  private base = `${environment.apiUrl}/chatbot`;

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.messages.push({
      sender: 'bot',
      text: '¡Hola! Soy tu asistente de FlowGov. Describe por voz o texto la situación del cliente para iniciar e indexar automáticamente el trámite.',
      timestamp: new Date()
    });
  }

  toggleChat(): void {
    this.isOpen = !this.isOpen;
  }

  selectTab(tab: 'chat' | 'tracking'): void {
    this.activeTab = tab;
  }

  // Simulated Voice Input
  startVoiceInput(): void {
    if (this.isRecording) {
      this.isRecording = false;
      return;
    }

    this.isRecording = true;
    
    // Check if browser supports speech recognition
    const SpeechRecognition = (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;
    if (SpeechRecognition) {
      const recognition = new SpeechRecognition();
      recognition.lang = 'es-ES';
      recognition.interimResults = false;
      recognition.maxAlternatives = 1;

      recognition.onresult = (event: any) => {
        const text = event.results[0][0].transcript;
        this.userInput = text;
        this.isRecording = false;
        this.sendMessage();
      };

      recognition.onerror = () => {
        this.isRecording = false;
        this.messages.push({
          sender: 'bot',
          text: 'Hubo un problema al procesar tu voz. Por favor escribe tu solicitud.',
          timestamp: new Date()
        });
      };

      recognition.onend = () => {
        this.isRecording = false;
      };

      recognition.start();
    } else {
      // Simulation backup if SpeechRecognition is not supported or permitted
      setTimeout(() => {
        if (this.isRecording) {
          this.userInput = 'Solicitud de instalación de medidor de luz para María Teresa Gómez en avenida Arce 2400';
          this.isRecording = false;
          this.sendMessage();
        }
      }, 3000);
    }
  }

  sendMessage(): void {
    if (!this.userInput.trim()) return;

    const userText = this.userInput.trim();
    this.messages.push({ sender: 'user', text: userText, timestamp: new Date() });
    this.userInput = '';
    this.loading = true;

    this.http.post<any>(`${this.base}/prompt`, { message: userText }).subscribe({
      next: (res) => {
        this.loading = false;
        this.messages.push({ sender: 'bot', text: res.response, timestamp: new Date() });
        if (res.extractedFields) {
          this.extractedData = res.extractedFields;
        }
      },
      error: () => {
        this.loading = false;
        this.messages.push({
          sender: 'bot',
          text: 'Lo siento, no pude procesar la solicitud en este momento.',
          timestamp: new Date()
        });
      }
    });
  }

  confirmAndStart(): void {
    if (!this.extractedData) return;

    this.loading = true;
    this.http.post<any>(`${this.base}/start-tramite`, this.extractedData).subscribe({
      next: (res) => {
        this.loading = false;
        this.confirmedTramiteId = res.tramiteId;
        this.extractedData = null;
        
        this.messages.push({
          sender: 'bot',
          text: `✅ Trámite ${res.tramiteId} iniciado correctamente. Puedes realizar el seguimiento en la pestaña superior.`,
          timestamp: new Date()
        });

        // Load initial tracking status
        this.loadTracking(res.tramiteId);
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  cancelExtraction(): void {
    this.extractedData = null;
    this.messages.push({
      sender: 'bot',
      text: 'Entendido. Cuéntame si deseas cambiar el tipo de solicitud o corregir los datos.',
      timestamp: new Date()
    });
  }

  loadTracking(tramiteId: string): void {
    this.http.get<TrackingStep[]>(`${this.base}/tracking/${tramiteId}`).subscribe({
      next: (steps) => {
        this.trackingSteps = steps;
        this.activeTab = 'tracking';
      }
    });
  }
}
