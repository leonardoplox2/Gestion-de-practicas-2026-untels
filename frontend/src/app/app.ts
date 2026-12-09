import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import Keycloak from 'keycloak-js';
import { opcionesDeMenu } from './menu';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly keycloak = inject(Keycloak);

  protected readonly usuario = this.keycloak.tokenParsed?.['preferred_username'] as string;
  protected readonly roles = this.keycloak.realmAccess?.roles ?? [];
  protected readonly menu = opcionesDeMenu(this.roles);

  protected salir(): void {
    this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
