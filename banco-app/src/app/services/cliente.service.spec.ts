import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { ClienteService } from './cliente.service';
import { Cliente } from '../models/cliente.model';

describe('ClienteService', () => {
  let service: ClienteService;
  let httpMock: HttpTestingController;
  const apiUrl = '/api/clientes';

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });
    service = TestBed.inject(ClienteService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('deberia crear el servicio', () => {
    expect(service).toBeTruthy();
  });

  describe('crear', () => {
    it('deberia crear un cliente', () => {
      const mockCliente: Cliente = {
        nombre: 'Test Cliente',
        genero: 'Masculino',
        edad: 30,
        identificacion: '1234567890',
        direccion: 'Test Address',
        telefono: '0987654321',
        contrasena: 'test123',
        estado: 'true'
      };

      service.crear(mockCliente).subscribe(cliente => {
        expect(cliente).toEqual(mockCliente);
      });

      const req = httpMock.expectOne(apiUrl);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(mockCliente);
      req.flush(mockCliente);
    });
  });

  describe('obtenerTodos', () => {
    it('deberia obtener todos los clientes', () => {
      const mockClientes: Cliente[] = [
        {
          clienteId: 1,
          nombre: 'Test Cliente 1',
          genero: 'Masculino',
          edad: 30,
          identificacion: '1234567890',
          direccion: 'Test Address 1',
          telefono: '0987654321',
          contrasena: 'test123',
          estado: 'true'
        },
        {
          clienteId: 2,
          nombre: 'Test Cliente 2',
          genero: 'Femenino',
          edad: 25,
          identificacion: '0987654321',
          direccion: 'Test Address 2',
          telefono: '1234567890',
          contrasena: 'test456',
          estado: 'true'
        }
      ];

      service.obtenerTodos().subscribe(clientes => {
        expect(clientes).toEqual(mockClientes);
        expect(clientes.length).toBe(2);
      });

      const req = httpMock.expectOne(apiUrl);
      expect(req.request.method).toBe('GET');
      req.flush(mockClientes);
    });
  });

  describe('obtenerPorIdentificacion', () => {
    it('deberia obtener un cliente por identificacion', () => {
      const mockCliente: Cliente = {
        clienteId: 1,
        nombre: 'Test Cliente',
        genero: 'Masculino',
        edad: 30,
        identificacion: '1234567890',
        direccion: 'Test Address',
        telefono: '0987654321',
        contrasena: 'test123',
        estado: 'true'
      };

      service.obtenerPorIdentificacion('1234567890').subscribe(cliente => {
        expect(cliente).toEqual(mockCliente);
      });

      const req = httpMock.expectOne(`${apiUrl}/1234567890`);
      expect(req.request.method).toBe('GET');
      req.flush(mockCliente);
    });
  });

  describe('actualizar', () => {
    it('deberia actualizar un cliente', () => {
      const mockCliente: Cliente = {
        clienteId: 1,
        nombre: 'Test Cliente Updated',
        genero: 'Masculino',
        edad: 31,
        identificacion: '1234567890',
        direccion: 'New Address',
        telefono: '0987654321',
        contrasena: 'test123',
        estado: 'true'
      };

      service.actualizar(mockCliente).subscribe(cliente => {
        expect(cliente).toEqual(mockCliente);
      });

      const req = httpMock.expectOne(apiUrl);
      expect(req.request.method).toBe('PUT');
      expect(req.request.body).toEqual(mockCliente);
      req.flush(mockCliente);
    });
  });

  describe('eliminar', () => {
    it('deberia eliminar un cliente por identificacion', () => {
      const identificacion = '1234567890';

      service.eliminar(identificacion).subscribe(response => {
        expect(response).toBeUndefined();
      });

      const req = httpMock.expectOne(`${apiUrl}/${identificacion}`);
      expect(req.request.method).toBe('DELETE');
      expect(req.request.headers.get('Content-Type')).toBe('application/json');
      expect(req.request.headers.get('Accept')).toBe('application/json');
      req.flush(null);
    });
  });
});
