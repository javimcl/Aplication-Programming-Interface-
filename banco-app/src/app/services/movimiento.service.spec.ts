import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { MovimientoService } from './movimiento.service';
import { Movimiento } from '../models/movimiento.model';

describe('MovimientoService', () => {
  let service: MovimientoService;
  let httpMock: HttpTestingController;
  const apiUrl = '/api/movimientos';

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });
    service = TestBed.inject(MovimientoService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('deberia crear el servicio', () => {
    expect(service).toBeTruthy();
  });

  describe('crear', () => {
    it('deberia crear un movimiento con headers correctos', () => {
      const mockMovimiento: Movimiento = {
        tipoMovimiento: 'Retiro',
        valor: 500,
        numeroCuenta: '123456',
        identificacion: '1234567890'
      };

      const mockResponse: Movimiento = {
        idMovimiento: 1,
        fecha: '2024-01-15',
        saldo: 500,
        ...mockMovimiento
      };

      service.crear(mockMovimiento).subscribe(movimiento => {
        expect(movimiento).toEqual(mockResponse);
      });

      const req = httpMock.expectOne(apiUrl);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(mockMovimiento);
      expect(req.request.headers.get('Content-Type')).toBe('application/json');
      expect(req.request.headers.get('Accept')).toBe('application/json');
      req.flush(mockResponse);
    });

    it('deberia crear un movimiento de deposito', () => {
      const mockMovimiento: Movimiento = {
        tipoMovimiento: 'Deposito',
        valor: 1000,
        numeroCuenta: '123456',
        identificacion: '1234567890'
      };

      service.crear(mockMovimiento).subscribe(movimiento => {
        expect(movimiento.tipoMovimiento).toBe('Deposito');
        expect(movimiento.valor).toBe(1000);
      });

      const req = httpMock.expectOne(apiUrl);
      expect(req.request.method).toBe('POST');
      req.flush({ ...mockMovimiento, idMovimiento: 2, fecha: '2024-01-15', saldo: 1000 });
    });
  });

  describe('obtenerPorNumeroCuenta', () => {
    it('deberia obtener movimientos por numero de cuenta', () => {
      const numeroCuenta = '123456';
      const mockMovimientos: Movimiento[] = [
        {
          idMovimiento: 1,
          fecha: '2024-01-15',
          tipoMovimiento: 'Deposito',
          valor: 500,
          saldo: 1500,
          numeroCuenta: '123456',
          identificacion: '1234567890'
        },
        {
          idMovimiento: 2,
          fecha: '2024-01-16',
          tipoMovimiento: 'Retiro',
          valor: 200,
          saldo: 1300,
          numeroCuenta: '123456',
          identificacion: '1234567890'
        }
      ];

      service.obtenerPorNumeroCuenta(numeroCuenta).subscribe(movimientos => {
        expect(movimientos).toEqual(mockMovimientos);
        expect(movimientos.length).toBe(2);
      });

      const req = httpMock.expectOne(`${apiUrl}/${numeroCuenta}`);
      expect(req.request.method).toBe('GET');
      expect(req.request.headers.get('Content-Type')).toBe('application/json');
      expect(req.request.headers.get('Accept')).toBe('application/json');
      req.flush(mockMovimientos);
    });

    it('deberia retornar array vacio si no hay movimientos', () => {
      const numeroCuenta = '999999';

      service.obtenerPorNumeroCuenta(numeroCuenta).subscribe(movimientos => {
        expect(movimientos).toEqual([]);
        expect(movimientos.length).toBe(0);
      });

      const req = httpMock.expectOne(`${apiUrl}/${numeroCuenta}`);
      expect(req.request.method).toBe('GET');
      req.flush([]);
    });
  });

  describe('eliminar', () => {
    it('deberia eliminar un movimiento por id', () => {
      const movimientoId = 1;

      service.eliminar(movimientoId).subscribe(response => {
        expect(response).toBeUndefined();
      });

      const req = httpMock.expectOne(`${apiUrl}/${movimientoId}`);
      expect(req.request.method).toBe('DELETE');
      expect(req.request.headers.get('Content-Type')).toBe('application/json');
      expect(req.request.headers.get('Accept')).toBe('application/json');
      req.flush(null);
    });
  });
});
