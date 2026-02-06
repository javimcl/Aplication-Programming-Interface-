import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { MovimientoReporte } from '../models/movimiento.model';

@Injectable({
  providedIn: 'root'
})
export class ReporteService {
  private readonly apiUrl = '/api/movimientos/reportes';
  private readonly headers = new HttpHeaders({
    'Content-Type': 'application/json',
    'Accept': 'application/json'
  });

  constructor(private readonly http: HttpClient) {}

  obtenerReporte(identificacion: string, fechaInicio: string, fechaFin: string): Observable<MovimientoReporte[]> {
    const params = {
      identificacion,
      fechaInicio,
      fechaFin
    };
    return this.http.get<MovimientoReporte[]>(this.apiUrl, {
      headers: this.headers,
      params
    });
  }
}
