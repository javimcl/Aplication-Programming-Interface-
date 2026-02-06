import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { CuentaService } from './cuenta.service';
import { Cuenta } from '../models/cuenta.model';

describe('CuentaService', () => {
  let service: CuentaService;
  let httpMock: HttpTestingController;
  const apiUrl = '/api/cuentas';

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });
    service = TestBed.inject(CuentaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('deberia crear el servicio', () => {
    expect(service).toBeTruthy();
  });

  describe('crear', () => {
    it('deberia crear una cuenta con headers correctos', () => {
      const mockCuenta: Cuenta = {
        numeroCuenta: 123456,
        tipoCuenta: 'Ahorro',
        saldoInicial: 1000,
        estado: 'Activo',
        identificacion: '1234567890'
      };

      const mockResponse: Cuenta = {
        idCuenta: 1,
        ...mockCuenta
      };

      service.crear(mockCuenta).subscribe(cuenta => {
        expect(cuenta).toEqual(mockResponse);
      });

      const req = httpMock.expectOne(apiUrl);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(mockCuenta);
      expect(req.request.headers.get('Content-Type')).toBe('application/json');
      expect(req.request.headers.get('Accept')).toBe('application/json');
      req.flush(mockResponse);
    });
  });

  describe('obtenerPorIdentificacion', () => {
    it('deberia obtener cuentas por identificacion', () => {
      const identificacion = '1234567890';
      const mockCuentas: Cuenta[] = [
        {
          idCuenta: 1,
          numeroCuenta: 123456,
          tipoCuenta: 'Ahorro',
          saldoInicial: 1000,
          estado: 'Activo',
          identificacion: '1234567890'
        },
        {
          idCuenta: 2,
          numeroCuenta: 789012,
          tipoCuenta: 'Corriente',
          saldoInicial: 2000,
          estado: 'Activo',
          identificacion: '1234567890'
        }
      ];

      service.obtenerPorIdentificacion(identificacion).subscribe(cuentas => {
        expect(cuentas).toEqual(mockCuentas);
        expect(cuentas.length).toBe(2);
      });

      const req = httpMock.expectOne(`${apiUrl}/${identificacion}`);
      expect(req.request.method).toBe('GET');
      expect(req.request.headers.get('Content-Type')).toBe('application/json');
      expect(req.request.headers.get('Accept')).toBe('application/json');
      req.flush(mockCuentas);
    });

    it('deberia retornar array vacio si no hay cuentas', () => {
      const identificacion = '9999999999';

      service.obtenerPorIdentificacion(identificacion).subscribe(cuentas => {
        expect(cuentas).toEqual([]);
        expect(cuentas.length).toBe(0);
      });

      const req = httpMock.expectOne(`${apiUrl}/${identificacion}`);
      expect(req.request.method).toBe('GET');
      req.flush([]);
    });
  });

  describe('actualizar', () => {
    it('deberia actualizar una cuenta con idCuenta', () => {
      const idCuenta = 1;
      const mockCuenta: Cuenta = {
        idCuenta: 1,
        numeroCuenta: 123456,
        tipoCuenta: 'Corriente',
        saldoInicial: 1500,
        estado: 'Activo',
        identificacion: '1234567890'
      };

      service.actualizar(idCuenta, mockCuenta).subscribe(cuenta => {
        expect(cuenta).toEqual(mockCuenta);
      });

      const req = httpMock.expectOne(`${apiUrl}/${idCuenta}`);
      expect(req.request.method).toBe('PUT');
      expect(req.request.body).toEqual(mockCuenta);
      expect(req.request.headers.get('Content-Type')).toBe('application/json');
      expect(req.request.headers.get('Accept')).toBe('application/json');
      req.flush(mockCuenta);
    });
  });

  describe('eliminar', () => {
    it('deberia eliminar una cuenta por id', () => {
      const cuentaId = 1;

      service.eliminar(cuentaId).subscribe(response => {
        expect(response).toBeUndefined();
      });

      const req = httpMock.expectOne(`${apiUrl}/${cuentaId}`);
      expect(req.request.method).toBe('DELETE');
      expect(req.request.headers.get('Content-Type')).toBe('application/json');
      expect(req.request.headers.get('Accept')).toBe('application/json');
      req.flush(null);
    });
  });
});
