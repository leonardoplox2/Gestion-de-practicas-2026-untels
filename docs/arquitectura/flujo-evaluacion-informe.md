# Flujo de evaluación del informe final

Así lo explicó el profesor del curso. Supuestos A5 a A8 de [`../requisitos/normativa.md`](../requisitos/normativa.md) y decisión técnica en el [ADR 0002](../adr/0002-evaluacion-informe-con-ia.md).

## 1. Proceso actual (manual)

```mermaid
flowchart LR
    A[Estudiante entrega<br/>informe impreso] --> B[Secretaría recibe<br/>el expediente]
    B --> C[Presidente de Comisión<br/>deriva a un docente]
    C --> D[Docente lee todo el informe<br/>y redacta observaciones a mano]
    D --> E{¿Conforme?}
    E -- No --> F[Estudiante corrige<br/>y vuelve a entregar] --> B
    E -- Sí --> G[Presidente emite dictamen]
```

## 2. Proceso propuesto (con IA)

```mermaid
flowchart TB
    subgraph EST[Estudiante]
        P1([Presenta informe F-06<br/>+ declaración jurada<br/>CU-23])
        P9([Recibe informe<br/>de evaluación])
    end

    subgraph SIS[Sistema]
        P2[Deriva el expediente<br/>al Presidente · CU-39]
    end

    subgraph PRE[Presidente de Comisión]
        P3[Asigna docente revisor<br/>CU-40]
        P7[Recibe el informe<br/>aprobado y lo entrega · CU-43]
    end

    subgraph IA[Módulo de IA]
        P4[Revisa el informe con base en<br/>reglamento + banco de observaciones<br/>+ plantilla · CU-41]
        P4b[Genera borrador:<br/>observaciones por sección]
    end

    subgraph DOC[Docente revisor]
        P5[Revisa cada observación:<br/>confirmar · modificar ·<br/>agregar · eliminar · CU-42]
        P6{¿Aprueba el informe<br/>de evaluación?}
    end

    subgraph SEC[Secretaría]
        P8[Registra y notifica<br/>al estudiante]
    end

    P1 --> P2 --> P3 --> P4 --> P4b --> P5 --> P6
    P6 -- Sigue editando --> P5
    P6 -- Aprueba --> P7 --> P8 --> P9
    P9 -- Resultado: Observado<br/>corrige y vuelve a presentar --> P1
    P9 -- Resultado: Conforme --> FIN([Dictamen y constancia<br/>CU-29, CU-30])
```

**Diferencia con el proceso actual:** el docente ya no empieza de cero. Recibe un borrador hecho por la IA con las observaciones por sección, y él lo confirma, corrige o completa. La IA acelera el trabajo, pero el docente da la última palabra.

## 3. Secuencia técnica de la preevaluación

```mermaid
sequenceDiagram
    actor D as Docente revisor
    participant F as Frontend (Angular)
    participant G as API Gateway
    participant P as Servicio practicas
    participant C as API de Gemini
    participant BD as PostgreSQL

    D->>F: Abre el expediente asignado
    F->>G: POST /informes/{id}/preevaluacion
    G->>P: Reenvía con token (rol DOCENTE)
    P->>BD: Lee informe, banco de observaciones y plantilla
    P->>C: Envía informe + criterios (salida JSON estructurada)
    C-->>P: Observaciones por sección (conforme / observado + motivo)
    P->>BD: Guarda borrador (origen = IA)
    P-->>F: Borrador del informe de evaluación
    D->>F: Confirma, modifica, agrega o elimina observaciones
    F->>P: PUT /informes/{id}/evaluacion
    P->>BD: Guarda cambios (origen = DOCENTE)
    D->>F: Aprueba y envía al Presidente
    F->>P: POST /informes/{id}/evaluacion/aprobar
    P->>BD: Estado = APROBADO_POR_DOCENTE
```

Si no hay clave o falla la API, `practicas` usa el evaluador simulado y el docente igual puede llenar las observaciones a mano.

## 4. Estados del informe de evaluación

```mermaid
stateDiagram-v2
    [*] --> Presentado: CU-23
    Presentado --> EnComision: CU-39 deriva
    EnComision --> Asignado: CU-40 asigna docente
    Asignado --> BorradorIA: CU-41 preevaluación
    BorradorIA --> EnRevisionDocente: CU-42
    EnRevisionDocente --> EnRevisionDocente: confirmar / modificar / agregar / eliminar
    EnRevisionDocente --> AprobadoPorDocente: aprueba
    AprobadoPorDocente --> Entregado: CU-43 Presidente → Secretaría → Estudiante
    Entregado --> Observado: resultado observado
    Entregado --> Conforme: resultado conforme
    Observado --> Presentado: estudiante corrige (S5)
    Conforme --> [*]: CU-29 dictamen
```
