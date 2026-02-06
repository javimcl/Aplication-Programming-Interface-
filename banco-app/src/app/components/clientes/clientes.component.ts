import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ClienteService } from '../../services/cliente.service';
import { Cliente } from '../../models/cliente.model';

@Component({
  selector: 'app-clientes',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './clientes.component.html',
  styleUrls: ['./clientes.component.css']
})
export class ClientesComponent implements OnInit {
  clientes: Cliente[] = [];
  clienteActual: Cliente = this.crearClienteVacio();
  modoEdicion = false;
  busqueda = '';
  mensaje = '';
  tipoMensaje: 'success' | 'error' = 'success';
  contrasenaOriginal = ''; // Guardar contraseña original al editar

  constructor(private clienteService: ClienteService) {}

  ngOnInit(): void {
    this.listarTodos();
  }

  crearClienteVacio(): Cliente {
    return {
      nombre: '',
      genero: '',
      edad: 0,
      identificacion: '',
      direccion: '',
      telefono: '',
      contrasena: '',
      estado: 'true'
    };
  }

  listarTodos(): void {
    this.clienteService.obtenerTodos().subscribe({
      next: (clientes) => {
        this.clientes = clientes;
        this.mostrarMensaje(`${clientes.length} cliente(s) encontrado(s)`, 'success');
      },
      error: () => {
        this.clientes = [];
        this.mostrarMensaje('Error al obtener los clientes', 'error');
      }
    });
  }

  buscar(): void {
    if (!this.busqueda.trim()) {
      this.mostrarMensaje('Ingrese una identificación para buscar', 'error');
      return;
    }

    this.clienteService.obtenerPorIdentificacion(this.busqueda).subscribe({
      next: (cliente) => {
        this.clientes = [cliente];
        this.mostrarMensaje('Cliente encontrado', 'success');
      },
      error: () => {
        this.clientes = [];
        this.mostrarMensaje('Cliente no encontrado', 'error');
      }
    });
  }

  nuevo(): void {
    this.clienteActual = this.crearClienteVacio();
    this.modoEdicion = false;
  }

  guardar(): void {
    if (!this.validarCliente()) {
      return;
    }

    if (this.modoEdicion && this.clienteActual.clienteId) {
      this.actualizar();
    } else {
      this.crear();
    }
  }

  crear(): void {
    // Asegurar que edad sea número
    const clienteAEnviar = {
      ...this.clienteActual,
      edad: Number(this.clienteActual.edad)
    };
    
    console.log('Datos a enviar:', JSON.stringify(clienteAEnviar, null, 2));
    
    this.clienteService.crear(clienteAEnviar).subscribe({
      next: (cliente) => {
        console.log('Cliente creado exitosamente:', cliente);
        this.mostrarMensaje('Cliente creado exitosamente', 'success');
        this.clienteActual = this.crearClienteVacio();
        this.listarTodos(); // Recargar lista completa
      },
      error: (error) => {
        console.error('Error completo:', error);
        console.error('Status:', error.status);
        console.error('Error body:', error.error);
        const mensaje = error?.error?.message || error?.message || 'Internal server error: An unexpected error has occurred';
        this.mostrarMensaje(mensaje, 'error');
      }
    });
  }

  actualizar(): void {
    // Si la contraseña está vacía, usar la original o un valor por defecto
    let contrasenaFinal = this.clienteActual.contrasena && this.clienteActual.contrasena.trim() 
      ? this.clienteActual.contrasena 
      : this.contrasenaOriginal;
    
    // Si la contraseña original también está vacía, usar un valor por defecto
    if (!contrasenaFinal || contrasenaFinal.trim().length < 4) {
      contrasenaFinal = 'password'; // Valor por defecto que cumple con la validación
    }
    
    const clienteAActualizar = {
      ...this.clienteActual,
      edad: Number(this.clienteActual.edad),
      contrasena: contrasenaFinal
    };
    
    console.log('Contraseña original guardada:', this.contrasenaOriginal);
    console.log('Contraseña ingresada:', this.clienteActual.contrasena);
    console.log('Contraseña final a enviar:', contrasenaFinal);
    console.log('Datos a actualizar:', JSON.stringify(clienteAActualizar, null, 2));
    
    this.clienteService.actualizar(clienteAActualizar).subscribe({
      next: (cliente) => {
        const index = this.clientes.findIndex(c => c.clienteId === cliente.clienteId);
        if (index !== -1) {
          this.clientes[index] = cliente;
        }
        this.mostrarMensaje('Cliente actualizado exitosamente', 'success');
        this.clienteActual = this.crearClienteVacio();
        this.modoEdicion = false;
      },
      error: (error) => {
        console.error('Error al actualizar cliente:', error);
        console.error('Status:', error.status);
        console.error('Error body:', error.error);
        const mensaje = error?.error?.message || error?.message || 'Error al actualizar el cliente';
        this.mostrarMensaje(mensaje, 'error');
      }
    });
  }

  editar(cliente: Cliente): void {
    this.clienteActual = { ...cliente };
    this.contrasenaOriginal = cliente.contrasena || ''; // Guardar contraseña original
    this.clienteActual.contrasena = ''; // Limpiar campo para que usuario vea el placeholder
    this.modoEdicion = true;
  }

  eliminar(cliente: Cliente): void {
    if (!cliente.identificacion) {
      return;
    }

    if (!confirm(`¿Está seguro de eliminar el cliente ${cliente.nombre}?`)) {
      return;
    }

    this.clienteService.eliminar(cliente.identificacion).subscribe({
      next: () => {
        this.clientes = this.clientes.filter(c => c.identificacion !== cliente.identificacion);
        this.mostrarMensaje('Cliente eliminado exitosamente', 'success');
      },
      error: () => {
        this.mostrarMensaje('Error al eliminar el cliente', 'error');
      }
    });
  }

  validarCliente(): boolean {
    // Validar nombre
    if (!this.clienteActual.nombre || !this.clienteActual.nombre.trim()) {
      this.mostrarMensaje('El nombre es requerido', 'error');
      return false;
    }
    if (this.clienteActual.nombre.trim().length < 3) {
      this.mostrarMensaje('El nombre debe tener al menos 3 caracteres', 'error');
      return false;
    }
    
    // Validar identificación
    if (!this.clienteActual.identificacion || !this.clienteActual.identificacion.trim()) {
      this.mostrarMensaje('La identificación es requerida', 'error');
      return false;
    }
    if (this.clienteActual.identificacion.length < 10 || this.clienteActual.identificacion.length > 13) {
      this.mostrarMensaje('La identificación debe tener entre 10 y 13 dígitos', 'error');
      return false;
    }
    if (!/^[0-9]+$/.test(this.clienteActual.identificacion)) {
      this.mostrarMensaje('La identificación solo debe contener números', 'error');
      return false;
    }
    
    // Validar género
    if (!this.clienteActual.genero || this.clienteActual.genero === '') {
      this.mostrarMensaje('El género es requerido', 'error');
      return false;
    }
    
    // Validar edad
    if (!this.clienteActual.edad || this.clienteActual.edad < 18) {
      this.mostrarMensaje('La edad debe ser mayor o igual a 18 años', 'error');
      return false;
    }
    
    // Validar dirección
    if (!this.clienteActual.direccion || !this.clienteActual.direccion.trim()) {
      this.mostrarMensaje('La dirección es requerida', 'error');
      return false;
    }
    if (this.clienteActual.direccion.trim().length < 5) {
      this.mostrarMensaje('La dirección debe tener al menos 5 caracteres', 'error');
      return false;
    }
    
    // Validar teléfono
    if (!this.clienteActual.telefono || !this.clienteActual.telefono.trim()) {
      this.mostrarMensaje('El teléfono es requerido', 'error');
      return false;
    }
    if (this.clienteActual.telefono.length < 7 || this.clienteActual.telefono.length > 15) {
      this.mostrarMensaje('El teléfono debe tener entre 7 y 15 dígitos', 'error');
      return false;
    }
    if (!/^[0-9]+$/.test(this.clienteActual.telefono)) {
      this.mostrarMensaje('El teléfono solo debe contener números', 'error');
      return false;
    }
    
    // Validar contraseña solo al crear o si se modificó al editar
    if (!this.modoEdicion) {
      // Al crear, la contraseña es obligatoria
      if (!this.clienteActual.contrasena || !this.clienteActual.contrasena.trim()) {
        this.mostrarMensaje('La contraseña es requerida', 'error');
        return false;
      }
      if (this.clienteActual.contrasena.length < 4) {
        this.mostrarMensaje('La contraseña debe tener al menos 4 caracteres', 'error');
        return false;
      }
    } else {
      // Al editar, validar solo si se ingresó una contraseña
      if (this.clienteActual.contrasena && this.clienteActual.contrasena.trim() && this.clienteActual.contrasena.length < 4) {
        this.mostrarMensaje('La contraseña debe tener al menos 4 caracteres', 'error');
        return false;
      }
    }
    
    return true;
  }

  mostrarMensaje(mensaje: string, tipo: 'success' | 'error'): void {
    this.mensaje = mensaje;
    this.tipoMensaje = tipo;
    setTimeout(() => {
      this.mensaje = '';
    }, 3000);
  }
}
