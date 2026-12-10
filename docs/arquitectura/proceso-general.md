# Diagrama del proceso general (propuesto)

El proceso de prácticas preprofesionales tiene cuatro etapas, según el RCO N.° 001-2020-UNTELS. Cada carril es un actor. Los códigos CU-xx remiten a [`../requisitos/casos-de-uso.md`](../requisitos/casos-de-uso.md). GitHub dibuja los diagramas Mermaid directamente.

```mermaid
flowchart TB
    subgraph EST[Estudiante]
        A1([Inicio]) --> A2[Solicitar carta de presentación<br/>CU-01]
        A5[Registrar entidad y plaza<br/>CU-08]
        A8[Registrar horas y actividades<br/>CU-16]
        A10[Presentar informe final<br/>con declaración jurada<br/>CU-23]
        A12([Recibe constancia])
    end

    subgraph DIR[Director de Escuela]
        B1{Evaluar solicitud<br/>CU-04}
        B2[Emitir carta F-01<br/>CU-06]
        B3[Emitir constancia de PPP<br/>CU-30]
    end

    subgraph COM[Comisión de Prácticas]
        C1{Verificar entidad<br/>Art. 20 · CU-11}
        C2[Registrar convenio o<br/>carta de aceptación · CU-12]
        C3[Asignar docente supervisor<br/>CU-15]
    end

    subgraph ENT[Entidad receptora]
        E1[Emitir certificado F-05<br/>CU-22]
    end

    subgraph EVA[Evaluación del informe]
        V1[[Subproceso con IA<br/>ver flujo-evaluacion-informe.md]]
    end

    A2 --> B1
    B1 -- Observada --> A2
    B1 -- Aprobada, máx. 48 h --> B2 --> A5
    A5 --> C1
    C1 -- Rechazada --> A5
    C1 -- Apta --> C2 --> C3 --> A8
    A8 --> E1 --> A10
    A10 --> V1
    V1 -- Observado --> A10
    V1 -- Conforme, dictamen del Presidente --> B3 --> A12
```

## Plazos que controla el sistema

| Tramo | Plazo | Regla |
|---|---|---|
| Solicitud → carta F-01 | 48 h | Art. 18 |
| Duración de la práctica | 3 meses o 300 h, con un máximo de 6 h/día o 30 h/semana | Art. 21 |
| Fin de la práctica → informe final | 30 días (+30 con una ampliación) | Art. 29, 30 |
| Informe → evaluación | 7 días hábiles | Art. 29 |
