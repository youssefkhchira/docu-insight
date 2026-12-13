import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface DocumentResult {
  id: string;
  originalFilename: string;
  extractedText: string;
  summary: string;
  documentType: string;
  keyPoints: string[];
  actionItems: string[];
  createdAt: string;
}

export interface JobUpdate {
  jobId: string;
  status: string;
  message: string;
  timestamp: string;
}

@Injectable({ providedIn: 'root' })
export class DocumentApiService {
  private http = inject(HttpClient);
  private base = 'http://localhost:8080/api/v1/documents';

  upload(jobId: string, file: File): Observable<DocumentResult> {
    const body = new FormData();
    body.append('file', file);
    return this.http.post<DocumentResult>(`${this.base}/${jobId}`, body);
  }

  recent(): Observable<DocumentResult[]> {
    return this.http.get<DocumentResult[]>(this.base);
  }
}
