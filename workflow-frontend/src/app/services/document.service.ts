import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface TramiteDocument {
  id: string;
  tramiteId: string;
  fileName: string;
  contentType: string;
  sizeBytes: number;
  uploadedBy: string;
  uploadedAt: string;
}

export interface DocumentAuditLog {
  id: string;
  userId: string;
  userName: string;
  action: string;
  details: string;
  timestamp: string;
}

export interface OnlyOfficeConfig {
  documentServerUrl: string;
  documentKey: string;
  documentUrl: string;
  fileName: string;
  fileType: string;
  mode: 'edit' | 'view';
  userId: string;
  userName: string;
  callbackUrl: string;
}

@Injectable({ providedIn: 'root' })
export class DocumentService {
  private base = `${environment.apiUrl}/tramites`;

  constructor(private http: HttpClient) {}

  list(tramiteId: string, nodeId: string): Observable<TramiteDocument[]> {
    return this.http.get<TramiteDocument[]>(
      `${this.base}/${tramiteId}/documents`,
      { params: { nodeId } }
    );
  }

  upload(tramiteId: string, nodeId: string, file: File): Observable<TramiteDocument> {
    const form = new FormData();
    form.append('file', file);
    return this.http.post<TramiteDocument>(
      `${this.base}/${tramiteId}/documents?nodeId=${nodeId}`,
      form
    );
  }

  getDownloadUrl(tramiteId: string, documentId: string, nodeId: string): Observable<{ url: string }> {
    return this.http.get<{ url: string }>(
      `${this.base}/${tramiteId}/documents/${documentId}/download-url`,
      { params: { nodeId } }
    );
  }

  getEditorConfig(tramiteId: string, documentId: string, nodeId: string): Observable<OnlyOfficeConfig> {
    return this.http.get<OnlyOfficeConfig>(
      `${this.base}/${tramiteId}/documents/${documentId}/editor`,
      { params: { nodeId } }
    );
  }

  getAudit(tramiteId: string, nodeId: string): Observable<DocumentAuditLog[]> {
    return this.http.get<DocumentAuditLog[]>(
      `${this.base}/${tramiteId}/documents/audit`,
      { params: { nodeId } }
    );
  }

  delete(tramiteId: string, documentId: string, nodeId: string): Observable<void> {
    return this.http.delete<void>(
      `${this.base}/${tramiteId}/documents/${documentId}`,
      { params: { nodeId } }
    );
  }
}
