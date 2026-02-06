import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Cuenta } from '../models/cuenta.model';

@Injectable({
  providedIn: 'root'
})
export class CuentaService {
  private readonly apiUrl = '/api/cuentas';
  private readonly headers = new HttpHeaders({
    'Content-Type': 'application/json',
    'Accept': 'application/json'
  });

  constructor(private http: HttpClient) {}

  crear(cuenta: Cuenta): Observable<Cuenta> {
    return this.http.post<Cuenta>(this.apiUrl, cuenta, { headers: this.headers });
  }

  obtenerPorIdentificacion(identificacion: string): Observable<Cuenta[]> {
    return this.http.get<Cuenta[]>(`${this.apiUrl}/${identificacion}`, {
      headers: this.headers
    });
  }

  actualizar(idCuenta: number, cuenta: Cuenta): Observable<Cuenta> {
    return this.http.put<Cuenta>(`${this.apiUrl}/${idCuenta}`, cuenta, { headers: this.headers });
  }

  eliminar(idCuenta: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${idCuenta}`, { headers: this.headers });
  }
}
