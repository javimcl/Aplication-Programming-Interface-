import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { FormsModule } from '@angular/forms';
import { of, throwError } from 'rxjs';
import { ClientesComponent } from './clientes.component';
import { ClienteService } from '../../services/cliente.service';
import { Cliente } from '../../models/cliente.model';

describe('ClientesComponent', () => {
  let component: ClientesComponent;
  let fixture: ComponentFixture<ClientesComponent>;
  let clienteService: jest.Mocked<ClienteService>;

  const mockCliente: Cliente = {
    clienteId: 1,
    nombre: 'Test Cliente',
    genero: 'masculino',
    edad: 30,
    identificacion: '1234567890',
    direccion: 'Test Address 123',
    telefono: '0987654321',
    contrasena: 'test123',
    estado: 'true'
  };

  beforeEach(async () => {
    const clienteServiceMock = {
      crear: jest.fn(),
      obtenerTodos: jest.fn().mockReturnValue(of([])),
      obtenerPorIdentificacion: jest.fn(),
      actualizar: jest.fn(),
      eliminar: jest.fn()
    };

    await TestBed.configureTestingModule({
      imports: [ClientesComponent, FormsModule],
      providers: [
        { provide: ClienteService, useValue: clienteServiceMock },
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ClientesComponent);
    component = fixture.componentInstance;
    clienteService = TestBed.inject(ClienteService) as jest.Mocked<ClienteService>;
  });

  it('deberia crear el componente', () => {
    expect(component).toBeTruthy();
  });

  describe('ngOnInit', () => {
    it('deberia llamar a listarTodos al inicializar', () => {
      clienteService.obtenerTodos.mockReturnValue(of([mockCliente]));
      
      component.ngOnInit();
      
      expect(clienteService.obtenerTodos).toHaveBeenCalled();
    });
  });

  describe('crearClienteVacio', () => {
    it('deberia crear un cliente vacio con valores por defecto', () => {
      const clienteVacio = component.crearClienteVacio();
      
      expect(clienteVacio.nombre).toBe('');
      expect(clienteVacio.estado).toBe('true');
      expect(clienteVacio.edad).toBe(0);
      expect(clienteVacio.genero).toBe('');
      expect(clienteVacio.identificacion).toBe('');
      expect(clienteVacio.direccion).toBe('');
      expect(clienteVacio.telefono).toBe('');
      expect(clienteVacio.contrasena).toBe('');
    });
  });

  describe('listarTodos', () => {
    it('deberia obtener todos los clientes exitosamente', () => {
      const mockClientes = [mockCliente];
      clienteService.obtenerTodos.mockReturnValue(of(mockClientes));

      component.listarTodos();

      expect(clienteService.obtenerTodos).toHaveBeenCalled();
      expect(component.clientes).toEqual(mockClientes);
      expect(component.mensaje).toContain('1 cliente(s) encontrado(s)');
      expect(component.tipoMensaje).toBe('success');
    });

    it('deberia manejar error al obtener clientes', () => {
      clienteService.obtenerTodos.mockReturnValue(throwError(() => new Error('Error')));

      component.listarTodos();

      expect(component.clientes).toEqual([]);
      expect(component.mensaje).toBe('Error al obtener los clientes');
      expect(component.tipoMensaje).toBe('error');
    });
  });

  describe('buscar', () => {
    it('deberia buscar cliente por identificacion exitosamente', () => {
      component.busqueda = '1234567890';
      clienteService.obtenerPorIdentificacion.mockReturnValue(of(mockCliente));

      component.buscar();

      expect(clienteService.obtenerPorIdentificacion).toHaveBeenCalledWith('1234567890');
      expect(component.clientes.length).toBe(1);
      expect(component.mensaje).toBe('Cliente encontrado');
    });

    it('deberia mostrar error si busqueda esta vacia', () => {
      component.busqueda = '';

      component.buscar();

      expect(clienteService.obtenerPorIdentificacion).not.toHaveBeenCalled();
      expect(component.mensaje).toBe('Ingrese una identificación para buscar');
      expect(component.tipoMensaje).toBe('error');
    });

    it('deberia manejar error al buscar cliente', () => {
      component.busqueda = '1234567890';
      clienteService.obtenerPorIdentificacion.mockReturnValue(throwError(() => new Error('Error')));

      component.buscar();

      expect(component.clientes.length).toBe(0);
      expect(component.mensaje).toBe('Cliente no encontrado');
      expect(component.tipoMensaje).toBe('error');
    });
  });

  describe('nuevo', () => {
    it('deberia resetear clienteActual y modoEdicion', () => {
      component.clienteActual = mockCliente;
      component.modoEdicion = true;

      component.nuevo();

      expect(component.clienteActual.nombre).toBe('');
      expect(component.modoEdicion).toBe(false);
    });
  });

  describe('crear', () => {
    it('deberia crear un cliente exitosamente', () => {
      component.clienteActual = { ...mockCliente };
      delete component.clienteActual.clienteId;
      clienteService.crear.mockReturnValue(of(mockCliente));
      clienteService.obtenerTodos.mockReturnValue(of([mockCliente]));

      component.crear();

      expect(clienteService.crear).toHaveBeenCalled();
      expect(component.mensaje).toBe('Cliente creado exitosamente');
      expect(component.tipoMensaje).toBe('success');
    });

    it('deberia convertir edad a numero al crear', () => {
      component.clienteActual = { ...mockCliente, edad: '25' as any };
      delete component.clienteActual.clienteId;
      clienteService.crear.mockReturnValue(of(mockCliente));
      clienteService.obtenerTodos.mockReturnValue(of([mockCliente]));

      component.crear();

      const llamada = clienteService.crear.mock.calls[0][0];
      expect(typeof llamada.edad).toBe('number');
      expect(llamada.edad).toBe(25);
    });

    it('deberia manejar error al crear cliente', () => {
      component.clienteActual = { ...mockCliente };
      const errorResponse = { error: { message: 'Error de validación' } };
      clienteService.crear.mockReturnValue(throwError(() => errorResponse));

      component.crear();

      expect(component.mensaje).toBe('Error de validación');
      expect(component.tipoMensaje).toBe('error');
    });

    it('deberia manejar error sin mensaje especifico', () => {
      component.clienteActual = { ...mockCliente };
      clienteService.crear.mockReturnValue(throwError(() => ({})));

      component.crear();

      expect(component.mensaje).toBe('Internal server error: An unexpected error has occurred');
      expect(component.tipoMensaje).toBe('error');
    });
  });

  describe('actualizar', () => {
    it('deberia actualizar un cliente exitosamente', () => {
      component.clientes = [mockCliente];
      component.clienteActual = { ...mockCliente };
      component.contrasenaOriginal = 'original123';
      clienteService.actualizar.mockReturnValue(of(mockCliente));

      component.actualizar();

      expect(clienteService.actualizar).toHaveBeenCalled();
      expect(component.mensaje).toBe('Cliente actualizado exitosamente');
      expect(component.modoEdicion).toBe(false);
    });

    it('deberia usar contrasena original si campo esta vacio', () => {
      component.clientes = [mockCliente];
      component.clienteActual = { ...mockCliente, contrasena: '' };
      component.contrasenaOriginal = 'original123';
      clienteService.actualizar.mockReturnValue(of(mockCliente));

      component.actualizar();

      const llamada = clienteService.actualizar.mock.calls[0][0];
      expect(llamada.contrasena).toBe('original123');
    });

    it('deberia usar password por defecto si ambas contrasenas estan vacias', () => {
      component.clientes = [mockCliente];
      component.clienteActual = { ...mockCliente, contrasena: '' };
      component.contrasenaOriginal = '';
      clienteService.actualizar.mockReturnValue(of(mockCliente));

      component.actualizar();

      const llamada = clienteService.actualizar.mock.calls[0][0];
      expect(llamada.contrasena).toBe('password');
    });

    it('deberia actualizar cliente en la lista', () => {
      const clienteActualizado = { ...mockCliente, nombre: 'Nombre Actualizado' };
      component.clientes = [mockCliente];
      component.clienteActual = { ...mockCliente };
      clienteService.actualizar.mockReturnValue(of(clienteActualizado));

      component.actualizar();

      expect(component.clientes[0].nombre).toBe('Nombre Actualizado');
    });

    it('deberia manejar error al actualizar', () => {
      component.clienteActual = { ...mockCliente };
      const errorResponse = { error: { message: 'Error al actualizar' } };
      clienteService.actualizar.mockReturnValue(throwError(() => errorResponse));

      component.actualizar();

      expect(component.mensaje).toBe('Error al actualizar');
      expect(component.tipoMensaje).toBe('error');
    });
  });

  describe('editar', () => {
    it('deberia cargar cliente para edicion', () => {
      component.editar(mockCliente);

      expect(component.clienteActual.nombre).toBe(mockCliente.nombre);
      expect(component.modoEdicion).toBe(true);
    });

    it('deberia guardar contrasena original y limpiar campo', () => {
      component.editar(mockCliente);

      expect(component.contrasenaOriginal).toBe('test123');
      expect(component.clienteActual.contrasena).toBe('');
    });
  });

  describe('eliminar', () => {
    it('deberia eliminar un cliente exitosamente', () => {
      component.clientes = [mockCliente];
      clienteService.eliminar.mockReturnValue(of(undefined));
      jest.spyOn(window, 'confirm').mockReturnValue(true);

      component.eliminar(mockCliente);

      expect(clienteService.eliminar).toHaveBeenCalledWith('1234567890');
      expect(component.clientes.length).toBe(0);
      expect(component.mensaje).toBe('Cliente eliminado exitosamente');
    });

    it('no deberia eliminar si el usuario cancela', () => {
      component.clientes = [mockCliente];
      jest.spyOn(window, 'confirm').mockReturnValue(false);

      component.eliminar(mockCliente);

      expect(clienteService.eliminar).not.toHaveBeenCalled();
      expect(component.clientes.length).toBe(1);
    });

    it('no deberia eliminar si identificacion esta vacia', () => {
      const clienteSinId = { ...mockCliente, identificacion: '' };
      component.clientes = [clienteSinId];

      component.eliminar(clienteSinId);

      expect(clienteService.eliminar).not.toHaveBeenCalled();
    });

    it('deberia manejar error al eliminar', () => {
      component.clientes = [mockCliente];
      clienteService.eliminar.mockReturnValue(throwError(() => new Error('Error')));
      jest.spyOn(window, 'confirm').mockReturnValue(true);

      component.eliminar(mockCliente);

      expect(component.mensaje).toBe('Error al eliminar el cliente');
      expect(component.tipoMensaje).toBe('error');
    });
  });

  describe('validarCliente', () => {
    it('deberia validar cliente correctamente', () => {
      component.clienteActual = { ...mockCliente };
      component.modoEdicion = false;

      const resultado = component.validarCliente();

      expect(resultado).toBe(true);
    });

    it('deberia fallar si nombre esta vacio', () => {
      component.clienteActual = { ...mockCliente, nombre: '' };

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('El nombre es requerido');
    });

    it('deberia fallar si nombre tiene menos de 3 caracteres', () => {
      component.clienteActual = { ...mockCliente, nombre: 'AB' };

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('El nombre debe tener al menos 3 caracteres');
    });

    it('deberia fallar si identificacion esta vacia', () => {
      component.clienteActual = { ...mockCliente, identificacion: '' };

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('La identificación es requerida');
    });

    it('deberia fallar si identificacion tiene menos de 10 digitos', () => {
      component.clienteActual = { ...mockCliente, identificacion: '123456789' };

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('La identificación debe tener entre 10 y 13 dígitos');
    });

    it('deberia fallar si identificacion contiene letras', () => {
      component.clienteActual = { ...mockCliente, identificacion: '12345678AB' };

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('La identificación solo debe contener números');
    });

    it('deberia fallar si genero esta vacio', () => {
      component.clienteActual = { ...mockCliente, genero: '' };

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('El género es requerido');
    });

    it('deberia fallar si edad es menor a 18', () => {
      component.clienteActual = { ...mockCliente, edad: 17 };

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('La edad debe ser mayor o igual a 18 años');
    });

    it('deberia fallar si direccion esta vacia', () => {
      component.clienteActual = { ...mockCliente, direccion: '' };

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('La dirección es requerida');
    });

    it('deberia fallar si direccion tiene menos de 5 caracteres', () => {
      component.clienteActual = { ...mockCliente, direccion: 'Cll' };

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('La dirección debe tener al menos 5 caracteres');
    });

    it('deberia fallar si telefono esta vacio', () => {
      component.clienteActual = { ...mockCliente, telefono: '' };

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('El teléfono es requerido');
    });

    it('deberia fallar si telefono tiene menos de 7 digitos', () => {
      component.clienteActual = { ...mockCliente, telefono: '123456' };

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('El teléfono debe tener entre 7 y 15 dígitos');
    });

    it('deberia fallar si telefono contiene letras', () => {
      component.clienteActual = { ...mockCliente, telefono: '12345ABC' };

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('El teléfono solo debe contener números');
    });

    it('deberia fallar si contrasena esta vacia al crear', () => {
      component.clienteActual = { ...mockCliente, contrasena: '' };
      component.modoEdicion = false;

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('La contraseña es requerida');
    });

    it('deberia fallar si contrasena tiene menos de 4 caracteres al crear', () => {
      component.clienteActual = { ...mockCliente, contrasena: '123' };
      component.modoEdicion = false;

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('La contraseña debe tener al menos 4 caracteres');
    });

    it('deberia permitir contrasena vacia al editar', () => {
      component.clienteActual = { ...mockCliente, contrasena: '' };
      component.modoEdicion = true;

      const resultado = component.validarCliente();

      expect(resultado).toBe(true);
    });

    it('deberia validar contrasena si se ingresa al editar', () => {
      component.clienteActual = { ...mockCliente, contrasena: '12' };
      component.modoEdicion = true;

      const resultado = component.validarCliente();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('La contraseña debe tener al menos 4 caracteres');
    });
  });

  describe('guardar', () => {
    it('deberia llamar a crear cuando no esta en modo edicion', () => {
      component.clienteActual = { ...mockCliente };
      delete component.clienteActual.clienteId;
      component.modoEdicion = false;
      clienteService.crear.mockReturnValue(of(mockCliente));
      clienteService.obtenerTodos.mockReturnValue(of([mockCliente]));
      jest.spyOn(component, 'crear');

      component.guardar();

      expect(component.crear).toHaveBeenCalled();
    });

    it('deberia llamar a actualizar cuando esta en modo edicion', () => {
      component.clienteActual = { ...mockCliente };
      component.modoEdicion = true;
      clienteService.actualizar.mockReturnValue(of(mockCliente));
      jest.spyOn(component, 'actualizar');

      component.guardar();

      expect(component.actualizar).toHaveBeenCalled();
    });

    it('no deberia guardar si validacion falla', () => {
      component.clienteActual = { ...mockCliente, nombre: '' };
      jest.spyOn(component, 'crear');
      jest.spyOn(component, 'actualizar');

      component.guardar();

      expect(component.crear).not.toHaveBeenCalled();
      expect(component.actualizar).not.toHaveBeenCalled();
    });
  });

  describe('mostrarMensaje', () => {
    it('deberia mostrar mensaje y ocultarlo despues de 3 segundos', (done) => {
      jest.useFakeTimers();
      
      component.mostrarMensaje('Test mensaje', 'success');
      
      expect(component.mensaje).toBe('Test mensaje');
      expect(component.tipoMensaje).toBe('success');
      
      jest.advanceTimersByTime(3000);
      
      expect(component.mensaje).toBe('');
      
      jest.useRealTimers();
      done();
    });

    it('deberia mostrar mensaje de error', () => {
      component.mostrarMensaje('Error test', 'error');
      
      expect(component.mensaje).toBe('Error test');
      expect(component.tipoMensaje).toBe('error');
    });
  });
});
