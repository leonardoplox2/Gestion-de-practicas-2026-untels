import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import {
  createInterceptorCondition,
  INCLUDE_BEARER_TOKEN_INTERCEPTOR_CONFIG,
  IncludeBearerTokenCondition,
  includeBearerTokenInterceptor,
  provideKeycloak,
} from 'keycloak-angular';
import { routes } from './app.routes';
import { API_URL, KEYCLOAK } from './config';

// Solo las llamadas al gateway llevan el token.
const llamadasAlGateway = createInterceptorCondition<IncludeBearerTokenCondition>({
  urlPattern: new RegExp(`^${API_URL}(/.*)?$`, 'i'),
});

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideKeycloak({
      config: KEYCLOAK,
      initOptions: { onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false },
    }),
    { provide: INCLUDE_BEARER_TOKEN_INTERCEPTOR_CONFIG, useValue: [llamadasAlGateway] },
    provideHttpClient(withInterceptors([includeBearerTokenInterceptor])),
    provideRouter(routes, withComponentInputBinding()),
  ],
};
