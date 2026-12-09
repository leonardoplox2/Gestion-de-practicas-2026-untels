import { Injectable, inject } from '@angular/core';
import Keycloak from 'keycloak-js';
import { nombresDeRoles, opcionesDeMenu } from './menu';

/** Datos del usuario autenticado, leídos del token de Keycloak. */
@Injectable({ providedIn: 'root' })
export class Sesion {
  private readonly keycloak = inject(Keycloak);

  readonly usuario = (this.keycloak.tokenParsed?.['preferred_username'] as string) ?? '';
  readonly nombre = (this.keycloak.tokenParsed?.['name'] as string) ?? this.usuario;
  readonly roles = this.keycloak.realmAccess?.roles ?? [];
  readonly rolLegible = nombresDeRoles(this.roles);
  readonly menu = opcionesDeMenu(this.roles);
  readonly iniciales = this.nombre.split(' ').map((p) => p[0]).slice(0, 2).join('').toUpperCase();

  salir(): void {
    this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
