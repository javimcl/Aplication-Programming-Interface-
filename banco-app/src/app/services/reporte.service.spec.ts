import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { ReporteService } from './reporte.service';
import { MovimientoReporte } from '../models/movimiento.model';

describe('ReporteService', () => {
  let service: ReporteService;
  let httpMock: HttpTestingController;
  const apiUrl = '/api/movimientos/reportes';

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });
    service = TestBed.inject(ReporteService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('deberia crear el servicio', () => {
    expect(service).toBeTruthy();
  });

  describe('obtenerReporte', () => {
    it('deberia obtener reporte de movimientos con todos los parametros', () => {
      const mockReporte: MovimientoReporte[] = [
        {
          fecha: '2024-01-15',
          cliente: 'Juan Perez',
          numeroCuenta: '123456',
          tipo: 'Ahorro',
          saldoInicial: 1000,
          estado: true,
          movimiento: 500,
          saldoDisponible: 1500
        },
        {
          fecha: '2024-01-20',
          cliente: 'Juan Perez',
          numeroCuenta: '123456',
          tipo: 'Ahorro',
          saldoInicial: 1500,
          estado: true,
          movimiento: -200,
          saldoDisponible: 1300
        }
      ];

      const identificacion = '1234567890';
      const fechaInicio = '2024-01-01';
      const fechaFin = '2024-01-31';

      service.obtenerReporte(identificacion, fechaInicio, fechaFin).subscribe(reporte => {
        expect(reporte).toEqual(mockReporte);
        expect(reporte.length).toBe(2);
      });

      const req = httpMock.expectOne(
        `${apiUrl}?identificacion=${identificacion}&fechaInicio=${fechaInicio}&fechaFin=${fechaFin}`
      );
      expect(req.request.method).toBe('GET');
      expect(req.request.params.get('identificacion')).toBe(identificacion);
      expect(req.request.params.get('fechaInicio')).toBe(fechaInicio);
      expect(req.request.params.get('fechaFin')).toBe(fechaFin);
      expect(req.request.headers.get('Content-Type')).toBe('application/json');
      expect(req.request.headers.get('Accept')).toBe('application/json');
      req.flush(mockReporte);
    });

    it('deberia retornar array vacio si no hay movimientos en el rango', () => {
      const identificacion = '1234567890';
      const fechaInicio = '2024-02-01';
      const fechaFin = '2024-02-28';

      service.obtenerReporte(identificacion, fechaInicio, fechaFin).subscribe(reporte => {
        expect(reporte).toEqual([]);
        expect(reporte.length).toBe(0);
      });

      const req = httpMock.expectOne(
        `${apiUrl}?identificacion=${identificacion}&fechaInicio=${fechaInicio}&fechaFin=${fechaFin}`
      );
      expect(req.request.method).toBe('GET');
      req.flush([]);
    });

    it('deberia manejar movimientos con estado inactivo', () => {
      const mockReporte: MovimientoReporte[] = [
        {
          fecha: '2024-01-15',
          cliente: 'Maria Lopez',
          numeroCuenta: '789012',
          tipo: 'Corriente',
          saldoInicial: 2000,
          estado: false,
          movimiento: -500,
          saldoDisponible: 1500
        }
      ];

      const identificacion = '9876543210';
      const fechaInicio = '2024-01-01';
      const fechaFin = '2024-01-31';

      service.obtenerReporte(identificacion, fechaInicio, fechaFin).subscribe(reporte => {
        expect(reporte[0].estado).toBe(false);
        expect(reporte[0].movimiento).toBeLessThan(0);
      });

      const req = httpMock.expectOne(
        `${apiUrl}?identificacion=${identificacion}&fechaInicio=${fechaInicio}&fechaFin=${fechaFin}`
      );
      req.flush(mockReporte);
    });
  });
});
